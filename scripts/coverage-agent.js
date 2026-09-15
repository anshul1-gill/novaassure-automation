#!/usr/bin/env node

const fs = require('fs');
const path = require('path');

const repoRoot = process.cwd();
const args = process.argv.slice(2);

const options = {
  input: '',
  text: '',
  outputDir: path.join(repoRoot, 'automation-knowledge'),
  capability: '',
};

for (let index = 0; index < args.length; index += 1) {
  const arg = args[index];
  if (arg === '--input' && args[index + 1]) {
    options.input = path.resolve(repoRoot, args[index + 1]);
    index += 1;
  } else if (arg === '--text' && args[index + 1]) {
    options.text = args[index + 1];
    index += 1;
  } else if (arg === '--out' && args[index + 1]) {
    options.outputDir = path.resolve(repoRoot, args[index + 1]);
    index += 1;
  } else if (arg === '--capability' && args[index + 1]) {
    options.capability = args[index + 1];
    index += 1;
  }
}

function exists(filePath) {
  return fs.existsSync(filePath);
}

function readJson(filePath, fallback) {
  if (!exists(filePath)) return fallback;
  return JSON.parse(fs.readFileSync(filePath, 'utf8'));
}

function writeJson(filePath, value) {
  fs.writeFileSync(filePath, `${JSON.stringify(value, null, 2)}\n`);
}

function readRequirementInput() {
  if (options.text) {
    return {
      source: { type: 'cli-text' },
      rawText: options.text,
    };
  }

  if (options.input) {
    const raw = fs.readFileSync(options.input, 'utf8');
    try {
      const parsed = JSON.parse(raw);
      return {
        source: { type: 'json-file', path: path.relative(repoRoot, options.input) },
        ...parsed,
        rawText: JSON.stringify(parsed, null, 2),
      };
    } catch {
      return {
        source: { type: 'text-file', path: path.relative(repoRoot, options.input) },
        rawText: raw,
      };
    }
  }

  return {
    source: { type: 'default-status-exceptions' },
    rawText: 'Status and Exceptions module: GET api/asset-status/{assetId}, GET api/asset-status/exceptions, events table, activity feed, alerts, haul requests, assets, fill level, compactor statuses.',
  };
}

function tokensFromText(text) {
  return String(text)
    .toLowerCase()
    .split(/[^a-z0-9]+/)
    .filter((token) => token.length > 2 && !['the', 'and', 'for', 'with', 'from', 'that', 'this'].includes(token));
}

function unique(values) {
  return [...new Set(values.filter(Boolean))];
}

function scoreByTokens(text, tokens) {
  const value = String(text).toLowerCase();
  return tokens.reduce((score, token) => score + (value.includes(token) ? 1 : 0), 0);
}

function normalizeEndpoint(endpoint) {
  if (!endpoint) return '';
  let value = String(endpoint)
    .replace(/{{\s*[^}]+_url\s*}}/gi, '')
    .replace(/{{\s*base_url\s*}}/gi, '')
    .replace(/^https?:\/\/[^/]+\//i, '')
    .replace(/^localhost:\d+\//i, '')
    .replace(/^\//, '')
    .replace(/\?.*$/, '')
    .replace(/['"`]/g, '')
    .trim();

  value = value.replace(/\{[^}]+\}/g, '{id}');
  value = value.replace(/\/\d+(?=\/|$)/g, '/{id}');
  value = value.replace(/\/[0-9a-f]{16,}(?=\/|$)/gi, '/{id}');
  return value;
}

function extractMentionedEndpoints(text) {
  const endpoints = new Set();
  const patterns = [
    /\b(?:GET|POST|PUT|DELETE|PATCH)\s+((?:\/?api\/|\/?dashboard\/|\/?events\/|\/?remote-device-management\/)[^\s,;]+)/gi,
    /[`"']((?:\/?api\/|\/?dashboard\/|\/?events\/|\/?remote-device-management\/)[^`"'\s,;]+)[`"']/gi,
  ];

  for (const pattern of patterns) {
    for (const match of String(text).matchAll(pattern)) {
      const normalized = normalizeEndpoint(match[1]);
      if (normalized) endpoints.add(normalized);
    }
  }
  return [...endpoints].sort();
}

function capabilityText(capability) {
  return [
    capability.id,
    capability.name,
    ...(capability.jiraModules || []),
    ...(capability.relatedCapabilities || []),
    ...(capability.endpoints || []).map((endpoint) => endpoint.endpoint),
    ...(capability.automation?.apiTests || []).map((item) => item.className),
    ...(capability.automation?.uiTests || []).map((item) => item.className),
    ...(capability.automation?.pageObjects || []).map((item) => item.className),
  ].join(' ');
}

function endpointText(endpoint) {
  return [
    endpoint.endpoint,
    endpoint.methods?.join(' '),
    endpoint.tokens?.join(' '),
    endpoint.javaTests?.map((item) => `${item.className} ${item.file}`).join(' '),
    endpoint.postmanRequests?.map((item) => `${item.folder} ${item.name}`).join(' '),
  ].join(' ');
}

function findCapabilityMatches(graph, requirementText) {
  const tokens = tokensFromText(requirementText);
  let matches = graph.capabilities
    .map((capability) => {
      const forced = options.capability && capability.id === options.capability ? 1000 : 0;
      const score = forced + scoreByTokens(capabilityText(capability), tokens);
      return { capability, score };
    })
    .filter((entry) => entry.score > 0)
    .sort((a, b) => b.score - a.score)
    .map((entry) => ({
      id: entry.capability.id,
      name: entry.capability.name,
      score: entry.score,
      owners: entry.capability.owners,
      relatedCapabilities: entry.capability.relatedCapabilities,
      regressionSuites: entry.capability.regressionSuites,
      coverage: entry.capability.coverage,
    }));
  if (options.capability) {
    matches = matches.filter((entry) => entry.id === options.capability);
  }
  return matches;
}

function findEndpointMatches(catalog, graph, requirementText, mentionedEndpoints, capabilityMatches) {
  const tokens = tokensFromText(requirementText);
  const mentionedSet = new Set(mentionedEndpoints);
  const capabilityIds = new Set(capabilityMatches.map((item) => item.id));
  const capabilityEndpoints = new Set(
    graph.capabilities
      .filter((capability) => capabilityIds.has(capability.id))
      .flatMap((capability) => capability.endpoints || [])
      .map((endpoint) => endpoint.endpoint),
  );
  return catalog.endpoints
    .map((endpoint) => {
      const exact = mentionedSet.has(endpoint.endpoint) ? 25 : 0;
      const capabilityBoost = capabilityEndpoints.has(endpoint.endpoint) ? 10 : 0;
      const score = exact + capabilityBoost + scoreByTokens(endpointText(endpoint), tokens);
      return { endpoint, score };
    })
    .filter((entry) => {
      if (options.capability) return capabilityEndpoints.has(entry.endpoint.endpoint);
      if (mentionedSet.size > 0) return entry.score >= 10;
      return entry.score > 0;
    })
    .sort((a, b) => b.score - a.score)
    .slice(0, 80)
    .map((entry) => ({
      endpoint: entry.endpoint.endpoint,
      methods: entry.endpoint.methods,
      score: entry.score,
      javaTestCount: entry.endpoint.existingAutomation?.javaTestCount || 0,
      postmanRequestCount: entry.endpoint.existingAutomation?.postmanRequestCount || 0,
      docsCount: entry.endpoint.existingAutomation?.docsCount || 0,
      javaTests: entry.endpoint.javaTests || [],
      postmanRequests: entry.endpoint.postmanRequests || [],
      docs: entry.endpoint.docs || [],
    }));
}

function buildReuseCandidates(endpointMatches, graph, capabilityMatches) {
  const apiTests = [];
  const postmanRequests = [];
  const pageObjects = [];
  const testngSuites = [];

  for (const endpoint of endpointMatches) {
    for (const javaTest of endpoint.javaTests) {
      apiTests.push({
        endpoint: endpoint.endpoint,
        className: javaTest.className,
        file: javaTest.file,
        method: javaTest.method,
      });
    }
    for (const postmanRequest of endpoint.postmanRequests) {
      postmanRequests.push({
        endpoint: endpoint.endpoint,
        collection: postmanRequest.collection,
        folder: postmanRequest.folder,
        name: postmanRequest.name,
        method: postmanRequest.method,
        hasBody: postmanRequest.hasBody,
      });
    }
  }

  const capabilityIds = new Set(capabilityMatches.map((item) => item.id));
  for (const capability of graph.capabilities.filter((item) => capabilityIds.has(item.id))) {
    for (const pageObject of capability.automation?.pageObjects || []) {
      pageObjects.push({ capability: capability.name, ...pageObject });
    }
    for (const suite of capability.testngSuites || []) {
      testngSuites.push({ capability: capability.name, ...suite });
    }
  }

  return {
    apiTests: uniqueObjects(apiTests, (item) => `${item.file}:${item.endpoint}:${item.method}`),
    postmanRequests: uniqueObjects(postmanRequests, (item) => `${item.collection}:${item.folder}:${item.name}:${item.endpoint}`),
    pageObjects: uniqueObjects(pageObjects, (item) => `${item.file}:${item.capability}`),
    testngSuites: uniqueObjects(testngSuites, (item) => `${item.file}:${item.capability}`),
    frameworkDefaults: [
      {
        name: 'BaseApiTest',
        file: 'src/main/java/com/dits/novaassure/api/BaseApiTest.java',
        useFor: 'REST Assured authentication and doGet/doPost/doPut/doDelete helpers',
      },
    ],
  };
}

function uniqueObjects(values, keyFn) {
  const seen = new Set();
  const result = [];
  for (const value of values) {
    const key = keyFn(value);
    if (seen.has(key)) continue;
    seen.add(key);
    result.push(value);
  }
  return result;
}

function buildMissingCoverage(endpointMatches) {
  return endpointMatches
    .filter((endpoint) => endpoint.postmanRequestCount > 0 && endpoint.javaTestCount === 0)
    .map((endpoint) => ({
      endpoint: endpoint.endpoint,
      methods: endpoint.methods,
      reason: 'Postman request exists but no Java REST Assured test was found.',
      recommendedAction: 'Generate or extend a BaseApiTest-backed REST Assured test class.',
      priority: /asset-status|exception|alerts|activity|requests/i.test(endpoint.endpoint) ? 'High' : 'Medium',
    }));
}

function buildAutomationPlan(requirement, capabilityMatches, endpointMatches, reuseCandidates, missingCoverage, changeIndex) {
  const topCapability = capabilityMatches[0];
  const recommendedSuites = unique([
    ...capabilityMatches.flatMap((item) => item.regressionSuites || []),
    ...(changeIndex.regressionRecommendations || []).flatMap((item) => item.recommendedSuites || []),
  ]);

  const createApiTests = missingCoverage.slice(0, 12).map((gap) => ({
    endpoint: gap.endpoint,
    methods: gap.methods,
    targetBaseClass: 'BaseApiTest',
    suggestedClassName: suggestApiClassName(topCapability?.name || 'Feature'),
    suite: 'testng-api.xml',
    reason: gap.reason,
  }));

  return {
    strategy: missingCoverage.length > 0 ? 'reuse-and-generate-missing-coverage' : 'reuse-existing-automation',
    primaryCapability: topCapability?.name || '',
    recommendedSuites,
    reuseFirst: [
      'Use BaseApiTest for API auth and HTTP helpers.',
      'Reuse existing REST Assured test classes when endpoint coverage exists.',
      'Reuse existing page objects for UI verification flows.',
      'Add only missing high-value coverage.',
    ],
    createApiTests,
    extendExistingTests: reuseCandidates.apiTests.slice(0, 12).map((item) => ({
      className: item.className,
      file: item.file,
      endpoint: item.endpoint,
      reason: 'Endpoint already has Java automation nearby; extend this class if new assertions are needed.',
    })),
    uiReuse: reuseCandidates.pageObjects.slice(0, 12),
    riskNotes: buildRiskNotes(endpointMatches, missingCoverage, capabilityMatches),
    inputSource: requirement.source,
  };
}

function suggestApiClassName(capabilityName) {
  const words = String(capabilityName || 'Feature')
    .replace(/&/g, ' ')
    .split(/[^a-z0-9]+/i)
    .filter(Boolean);
  return `${words.map((word) => word[0].toUpperCase() + word.slice(1)).join('')}ApiTest`;
}

function buildRiskNotes(endpointMatches, missingCoverage, capabilityMatches) {
  const notes = [];
  if (missingCoverage.length > 0) {
    notes.push(`${missingCoverage.length} endpoint(s) have Postman coverage but no Java REST Assured coverage.`);
  }
  if (capabilityMatches.some((item) => item.id === 'status-exceptions')) {
    notes.push('Status & Exceptions changes can affect activity feed, alerts, haul requests, assets, and fill-level regression.');
  }
  if (endpointMatches.some((item) => /exception|alerts|activity|requests/i.test(item.endpoint))) {
    notes.push('Side-effect validation should include events/activity/alerts, not only HTTP status codes.');
  }
  return notes;
}

function buildCoveragePlan() {
  const catalog = readJson(path.join(options.outputDir, 'catalog.json'), { endpoints: [] });
  const graph = readJson(path.join(options.outputDir, 'qa-graph.json'), { capabilities: [] });
  const changeIndex = readJson(path.join(options.outputDir, 'git-change-index.json'), { regressionRecommendations: [] });
  const requirement = readRequirementInput();
  const requirementText = [
    requirement.rawText || '',
    JSON.stringify(requirement.analysis || {}),
    JSON.stringify(requirement.testCases || []),
    JSON.stringify(requirement.requirementGraph || {}),
  ].join('\n');

  const mentionedEndpoints = extractMentionedEndpoints(requirementText);
  const capabilityMatches = findCapabilityMatches(graph, requirementText);
  const endpointMatches = findEndpointMatches(catalog, graph, requirementText, mentionedEndpoints, capabilityMatches);
  const reuseCandidates = buildReuseCandidates(endpointMatches, graph, capabilityMatches);
  const missingCoverage = buildMissingCoverage(endpointMatches);
  const automationPlan = buildAutomationPlan(requirement, capabilityMatches, endpointMatches, reuseCandidates, missingCoverage, changeIndex);

  const coveredEndpoints = endpointMatches.filter((endpoint) => endpoint.javaTestCount > 0).length;
  const coveragePercent = endpointMatches.length === 0 ? 0 : Math.round((coveredEndpoints / endpointMatches.length) * 100);

  return {
    schemaVersion: '1.0',
    generatedAt: new Date().toISOString(),
    purpose: 'Coverage Agent output: decide reuse vs generate before Codex edits or n8n execution.',
    input: {
      source: requirement.source,
      mentionedEndpoints,
    },
    matchedCapabilities: capabilityMatches,
    matchedEndpoints: endpointMatches,
    coverageSummary: {
      matchedEndpointCount: endpointMatches.length,
      endpointsWithJavaCoverage: coveredEndpoints,
      endpointsWithPostmanCoverage: endpointMatches.filter((endpoint) => endpoint.postmanRequestCount > 0).length,
      missingJavaCoverage: missingCoverage.length,
      javaCoveragePercent: coveragePercent,
    },
    reuseCandidates,
    missingCoverage,
    automationPlan,
    nextAgentHandoff: {
      automationEngineer: 'Use automationPlan to edit or create Java/Selenium automation.',
      executionEngineer: 'Use automationPlan.recommendedSuites to run targeted Maven/TestNG suites.',
      validationEngineer: 'Use matchedCapabilities and riskNotes to validate side effects.',
    },
  };
}

function buildMarkdown(plan) {
  const lines = [];
  lines.push('# Coverage Agent Plan');
  lines.push('');
  lines.push(`Generated: ${plan.generatedAt}`);
  lines.push('');
  lines.push('## Coverage Summary');
  lines.push('');
  lines.push(`- Matched endpoints: ${plan.coverageSummary.matchedEndpointCount}`);
  lines.push(`- Java-covered endpoints: ${plan.coverageSummary.endpointsWithJavaCoverage}`);
  lines.push(`- Postman-covered endpoints: ${plan.coverageSummary.endpointsWithPostmanCoverage}`);
  lines.push(`- Missing Java coverage: ${plan.coverageSummary.missingJavaCoverage}`);
  lines.push(`- Java coverage: ${plan.coverageSummary.javaCoveragePercent}%`);
  lines.push('');
  lines.push('## Matched Capabilities');
  lines.push('');
  for (const capability of plan.matchedCapabilities.slice(0, 10)) {
    lines.push(`- ${capability.name} (${capability.id}) - score ${capability.score}`);
  }
  lines.push('');
  lines.push('## Missing Coverage');
  lines.push('');
  for (const gap of plan.missingCoverage.slice(0, 20)) {
    lines.push(`- ${gap.priority}: \`${gap.methods.join(',')} ${gap.endpoint}\` - ${gap.reason}`);
  }
  if (plan.missingCoverage.length === 0) lines.push('- No missing Java coverage found for matched endpoints.');
  lines.push('');
  lines.push('## Reuse Candidates');
  lines.push('');
  for (const item of plan.reuseCandidates.apiTests.slice(0, 12)) {
    lines.push(`- API: ${item.className} -> ${item.endpoint} (${item.file})`);
  }
  for (const item of plan.reuseCandidates.pageObjects.slice(0, 12)) {
    lines.push(`- UI: ${item.className} for ${item.capability} (${item.file})`);
  }
  lines.push('');
  lines.push('## Automation Plan');
  lines.push('');
  lines.push(`Strategy: ${plan.automationPlan.strategy}`);
  lines.push('');
  for (const item of plan.automationPlan.createApiTests.slice(0, 12)) {
    lines.push(`- Create/extend ${item.suggestedClassName} for \`${item.methods.join(',')} ${item.endpoint}\` in ${item.suite}`);
  }
  lines.push('');
  lines.push('## Recommended Suites');
  lines.push('');
  for (const suite of plan.automationPlan.recommendedSuites) {
    lines.push(`- ${suite}`);
  }
  lines.push('');
  return `${lines.join('\n')}\n`;
}

function main() {
  fs.mkdirSync(options.outputDir, { recursive: true });
  const plan = buildCoveragePlan();
  const outputPath = path.join(options.outputDir, 'coverage-plan.json');
  const markdownPath = path.join(options.outputDir, 'coverage-plan.md');
  writeJson(outputPath, plan);
  fs.writeFileSync(markdownPath, buildMarkdown(plan));
  console.log(`Coverage plan written to ${path.relative(repoRoot, outputPath)}`);
  console.log(`Coverage summary written to ${path.relative(repoRoot, markdownPath)}`);
  console.log(JSON.stringify(plan.coverageSummary, null, 2));
}

main();
