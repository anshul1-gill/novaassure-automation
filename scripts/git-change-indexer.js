#!/usr/bin/env node

const { execFileSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const repoRoot = process.cwd();
const args = process.argv.slice(2);

const options = {
  outputDir: path.join(repoRoot, 'automation-knowledge'),
  baseRef: 'HEAD',
};

for (let index = 0; index < args.length; index += 1) {
  const arg = args[index];
  if (arg === '--out' && args[index + 1]) {
    options.outputDir = path.resolve(repoRoot, args[index + 1]);
    index += 1;
  } else if (arg === '--base' && args[index + 1]) {
    options.baseRef = args[index + 1];
    index += 1;
  }
}

function runGit(argsForGit) {
  return execFileSync('git', argsForGit, {
    cwd: repoRoot,
    encoding: 'utf8',
    stdio: ['ignore', 'pipe', 'pipe'],
  }).trim();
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

function fileStatus() {
  const porcelain = runGit(['status', '--short']);
  if (!porcelain) return [];
  return porcelain.split('\n').map((line) => {
    const status = line.slice(0, 2).trim() || line.slice(0, 2);
    const file = line.slice(3).trim();
    return { status, file };
  });
}

function changedSinceBase() {
  try {
    const diff = runGit(['diff', '--name-status', options.baseRef]);
    if (!diff) return [];
    return diff.split('\n').map((line) => {
      const [status, ...rest] = line.split(/\s+/);
      return { status, file: rest.join(' ') };
    });
  } catch {
    return [];
  }
}

function diffForFile(file) {
  try {
    return runGit(['diff', '--', file]);
  } catch {
    return '';
  }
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

function extractEndpoints(text) {
  const endpoints = new Set();
  const patterns = [
    /\bdo(?:Get|Post|Put|Delete|Patch)\s*\(\s*["'`]([^"'`]+)["'`]/g,
    /\.(?:get|post|put|delete|patch)\s*\(\s*["'`]([^"'`]+)["'`]/g,
    /["'`]((?:\/?api\/|\/?dashboard\/|\/?events\/|\/?remote-device-management\/)[^"'`\s)]+)["'`]/g,
  ];

  for (const pattern of patterns) {
    for (const match of text.matchAll(pattern)) {
      const normalized = normalizeEndpoint(match[1]);
      if (!/(^api\/)|(^dashboard\/)|(^events\/)|(^remote-device-management\/)/i.test(normalized)) continue;
      if (normalized) endpoints.add(normalized);
    }
  }
  return [...endpoints].sort();
}

function classifyFile(file) {
  if (/src\/test\/java\/.*\/tests\/api\//.test(file)) return 'api-test';
  if (/src\/test\/java\//.test(file)) return 'ui-test';
  if (/src\/main\/java\/.*\/pages\//.test(file)) return 'page-object';
  if (/src\/main\/java\/.*\/api\//.test(file)) return 'api-core';
  if (/src\/main\/java\/.*\/jira\//.test(file)) return 'jira-integration';
  if (/src\/main\/java\/.*\/utilities\//.test(file)) return 'utility';
  if (/testng.*\.xml$/.test(file)) return 'testng-suite';
  if (/docs\//.test(file)) return 'docs';
  if (/\.json$/.test(file)) return 'json-artifact';
  if (/pom\.xml$/.test(file)) return 'build-config';
  return 'other';
}

function inferCapabilitiesForText(graph, text) {
  const value = text.toLowerCase();
  return graph.capabilities
    .map((capability) => {
      const tokens = [
        capability.id,
        capability.name,
        ...(capability.jiraModules || []),
        ...(capability.endpoints || []).map((endpoint) => endpoint.endpoint),
        ...(capability.automation?.apiTests || []).map((item) => item.className),
        ...(capability.automation?.uiTests || []).map((item) => item.className),
        ...(capability.automation?.pageObjects || []).map((item) => item.className),
      ];
      const score = tokens.reduce((sum, token) => {
        const normalized = String(token).toLowerCase();
        return normalized && value.includes(normalized) ? sum + 1 : sum;
      }, 0);
      return { capability, score };
    })
    .filter((entry) => entry.score > 0)
    .sort((a, b) => b.score - a.score)
    .map((entry) => entry.capability.id);
}

function buildChangeIndex() {
  const graph = readJson(path.join(options.outputDir, 'qa-graph.json'), { capabilities: [] });
  const catalog = readJson(path.join(options.outputDir, 'catalog.json'), { endpoints: [] });
  const workingTree = fileStatus();
  const diffFiles = changedSinceBase();
  const filesByName = new Map();

  for (const item of diffFiles) filesByName.set(item.file, { ...item, source: 'diff' });
  for (const item of workingTree) {
    filesByName.set(item.file, {
      ...(filesByName.get(item.file) || {}),
      ...item,
      source: filesByName.has(item.file) ? 'diff-and-working-tree' : 'working-tree',
    });
  }

  const changedFiles = [...filesByName.values()].map((item) => {
    const diff = item.file && exists(path.join(repoRoot, item.file)) ? diffForFile(item.file) : '';
    const endpoints = extractEndpoints(diff);
    const text = `${item.file}\n${diff}\n${endpoints.join('\n')}`;
    const capabilities = inferCapabilitiesForText(graph, text);
    return {
      file: item.file,
      status: item.status,
      source: item.source,
      type: classifyFile(item.file),
      endpoints,
      capabilities,
    };
  });

  const touchedCapabilities = [...new Set(changedFiles.flatMap((file) => file.capabilities))].sort();
  const touchedEndpoints = [...new Set(changedFiles.flatMap((file) => file.endpoints))].sort();
  const matchedEndpointCoverage = touchedEndpoints
    .map((endpoint) => catalog.endpoints.find((entry) => entry.endpoint === endpoint))
    .filter(Boolean)
    .map((entry) => ({
      endpoint: entry.endpoint,
      methods: entry.methods,
      javaTestCount: entry.existingAutomation?.javaTestCount || 0,
      postmanRequestCount: entry.existingAutomation?.postmanRequestCount || 0,
      primaryJavaClass: entry.javaTests?.[0]?.className || '',
      primaryJavaFile: entry.javaTests?.[0]?.file || '',
    }));

  const regressionRecommendations = graph.capabilities
    .filter((capability) => touchedCapabilities.includes(capability.id))
    .map((capability) => ({
      capabilityId: capability.id,
      capability: capability.name,
      impactedCapabilities: [capability.id, ...(capability.relatedCapabilities || [])],
      recommendedSuites: capability.regressionSuites || [],
      reasons: [
        `Changed files or endpoints matched ${capability.name}.`,
        ...capability.endpoints
          .filter((endpoint) => endpoint.postmanRequestCount > 0 && endpoint.javaTestCount === 0)
          .slice(0, 5)
          .map((endpoint) => `Coverage gap: ${endpoint.endpoint} has Postman coverage but no Java REST Assured test.`),
      ],
    }));

  return {
    schemaVersion: '1.0',
    generatedAt: new Date().toISOString(),
    baseRef: options.baseRef,
    repository: {
      root: repoRoot,
      name: path.basename(repoRoot),
    },
    changedFiles,
    touchedCapabilities,
    touchedEndpoints,
    matchedEndpointCoverage,
    regressionRecommendations,
    aiUsageContract: {
      purpose: 'Use this file for change-impact analysis before choosing regression suites or generating missing automation.',
      decisionFlow: [
        'Read touchedCapabilities.',
        'Check matchedEndpointCoverage for existing Java/Postman coverage.',
        'Use regressionRecommendations[].recommendedSuites for Maven/TestNG execution.',
        'Generate or edit automation only for uncovered high-risk endpoints or capabilities.',
      ],
    },
  };
}

function buildSummary(changeIndex) {
  const lines = [];
  lines.push('# Git Change Intelligence');
  lines.push('');
  lines.push(`Generated: ${changeIndex.generatedAt}`);
  lines.push(`Base ref: ${changeIndex.baseRef}`);
  lines.push('');
  lines.push('## Changed Files');
  lines.push('');
  for (const file of changeIndex.changedFiles) {
    lines.push(`- ${file.status} \`${file.file}\` (${file.type})`);
  }
  lines.push('');
  lines.push('## Touched Capabilities');
  lines.push('');
  for (const capability of changeIndex.touchedCapabilities) {
    lines.push(`- ${capability}`);
  }
  lines.push('');
  lines.push('## Regression Recommendations');
  lines.push('');
  for (const recommendation of changeIndex.regressionRecommendations) {
    lines.push(`- ${recommendation.capability}: ${recommendation.recommendedSuites.join(', ') || 'No suite mapped yet'}`);
  }
  lines.push('');
  return `${lines.join('\n')}\n`;
}

function main() {
  fs.mkdirSync(options.outputDir, { recursive: true });
  const changeIndex = buildChangeIndex();
  const outputPath = path.join(options.outputDir, 'git-change-index.json');
  const summaryPath = path.join(options.outputDir, 'git-change-summary.md');
  writeJson(outputPath, changeIndex);
  fs.writeFileSync(summaryPath, buildSummary(changeIndex));
  console.log(`Git change index written to ${path.relative(repoRoot, outputPath)}`);
  console.log(`Git change summary written to ${path.relative(repoRoot, summaryPath)}`);
  console.log(JSON.stringify({
    changedFiles: changeIndex.changedFiles.length,
    touchedCapabilities: changeIndex.touchedCapabilities,
    touchedEndpoints: changeIndex.touchedEndpoints,
  }, null, 2));
}

main();
