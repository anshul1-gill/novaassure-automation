#!/usr/bin/env node

const fs = require('fs');
const path = require('path');

const repoRoot = process.cwd();
const args = process.argv.slice(2);

const options = {
  outputDir: path.join(repoRoot, 'automation-knowledge'),
  postmanFiles: [],
};

const capabilityDefinitions = [
  {
    id: 'status-exceptions',
    name: 'Status & Exceptions',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Status', 'Exceptions', 'Events'],
    keywords: ['asset-status', 'exception', 'exceptions', 'status', 'event', 'events'],
    relatedCapabilities: ['activity-feed', 'alerts', 'haul-requests', 'assets', 'fill-level'],
    regressionSuites: ['testng-api.xml', 'testng-ui.xml', 'testng-tracking-regression.xml'],
  },
  {
    id: 'activity-feed',
    name: 'Activity Feed',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Activity', 'Events'],
    keywords: ['activity', 'events', 'loadlast'],
    relatedCapabilities: ['status-exceptions', 'alerts', 'tracking'],
    regressionSuites: ['testng-tracking-regression.xml', 'testng-ui.xml'],
  },
  {
    id: 'alerts',
    name: 'Alerts',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Alerts', 'Events', 'Exceptions'],
    keywords: ['alerts', 'alert'],
    relatedCapabilities: ['status-exceptions', 'activity-feed'],
    regressionSuites: ['testng-api.xml', 'testng-ui.xml'],
  },
  {
    id: 'haul-requests',
    name: 'Haul Requests',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Requests', 'Haul Requests', 'Tracking'],
    keywords: ['requests', 'haul', 'request'],
    relatedCapabilities: ['status-exceptions', 'activity-feed', 'assets'],
    regressionSuites: ['testng-request.xml', 'testng-tracking-regression.xml'],
  },
  {
    id: 'assets',
    name: 'Assets',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Assets', 'Tracking'],
    keywords: ['assets', 'asset', 'remote-device-management'],
    relatedCapabilities: ['status-exceptions', 'fill-level', 'tracking'],
    regressionSuites: ['testng-ui.xml', 'testng-tracking-regression.xml'],
  },
  {
    id: 'fill-level',
    name: 'Fill Level',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Fill Level', 'Compactor', 'Bin'],
    keywords: ['filllevel', 'fill-level', 'bin-fill-estimate', 'compactor-config'],
    relatedCapabilities: ['status-exceptions', 'assets', 'compactor'],
    regressionSuites: ['testng-tracking-regression.xml'],
  },
  {
    id: 'compactor',
    name: 'Compactor',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Compactor', 'Assets'],
    keywords: ['trashcompactor', 'compactor'],
    relatedCapabilities: ['fill-level', 'status-exceptions', 'assets'],
    regressionSuites: ['testng-tracking-regression.xml'],
  },
  {
    id: 'tracking',
    name: 'Tracking',
    owners: ['Frontend', 'QA'],
    jiraModules: ['Tracking', 'GPS', 'DNP'],
    keywords: ['tracking', 'gps', 'dnp', 'geotab'],
    relatedCapabilities: ['activity-feed', 'assets', 'status-exceptions'],
    regressionSuites: ['testng-tracking-regression.xml'],
  },
  {
    id: 'geofence',
    name: 'Geofence',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Geofence', 'Site View'],
    keywords: ['geofence', 'geofences', 'campus', 'floor'],
    relatedCapabilities: ['status-exceptions', 'tracking', 'assets'],
    regressionSuites: ['testng-ui.xml', 'testng-tracking-regression.xml'],
  },
  {
    id: 'auth',
    name: 'Authentication',
    owners: ['Backend', 'QA'],
    jiraModules: ['Auth', 'Login'],
    keywords: ['auth', 'login', 'refresh'],
    relatedCapabilities: [],
    regressionSuites: ['testng-api.xml', 'testng-ui.xml'],
  },
  {
    id: 'customer',
    name: 'Customer',
    owners: ['Backend', 'Frontend', 'QA'],
    jiraModules: ['Customer', 'Organization'],
    keywords: ['customers', 'customer', 'organization', 'organizations'],
    relatedCapabilities: ['auth', 'assets'],
    regressionSuites: ['testng-api.xml', 'testng-ui.xml'],
  },
];

for (let index = 0; index < args.length; index += 1) {
  const arg = args[index];
  if (arg === '--out' && args[index + 1]) {
    options.outputDir = path.resolve(repoRoot, args[index + 1]);
    index += 1;
  } else if (arg === '--postman' && args[index + 1]) {
    options.postmanFiles.push(path.resolve(repoRoot, args[index + 1]));
    index += 1;
  }
}

function exists(target) {
  return fs.existsSync(target);
}

function readText(filePath) {
  return fs.readFileSync(filePath, 'utf8');
}

function writeJson(filePath, value) {
  fs.writeFileSync(filePath, `${JSON.stringify(value, null, 2)}\n`);
}

function walk(dir, predicate = () => true, results = []) {
  if (!exists(dir)) return results;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (!['.git', 'target', 'test-output', 'reports', 'screenshots'].includes(entry.name)) {
        walk(fullPath, predicate, results);
      }
    } else if (predicate(fullPath)) {
      results.push(fullPath);
    }
  }
  return results;
}

function relative(filePath) {
  return path.relative(repoRoot, filePath);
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

function endpointTokens(endpoint) {
  return normalizeEndpoint(endpoint)
    .toLowerCase()
    .split(/[^a-z0-9]+/)
    .filter((token) => token.length > 2 && token !== 'api' && token !== 'id');
}

function inferModuleFromPath(filePath) {
  const rel = relative(filePath);
  const parts = rel.split(path.sep);
  const testIndex = parts.indexOf('novaassure');
  if (testIndex >= 0 && parts[testIndex + 1]) {
    if (parts[testIndex + 1] === 'tests' && parts[testIndex + 2] === 'api') return 'API';
    return parts[testIndex + 1];
  }
  if (rel.includes('/pages/')) return 'UI Pages';
  if (rel.includes('/utilities/')) return 'Utilities';
  if (rel.includes('/jira/')) return 'Jira';
  if (rel.includes('/api/')) return 'API Core';
  return 'General';
}

function extractPackage(source) {
  return source.match(/^\s*package\s+([\w.]+)\s*;/m)?.[1] || '';
}

function stripComments(source) {
  return source
    .replace(/\/\*[\s\S]*?\*\//g, '')
    .replace(/(^|[^:])\/\/.*$/gm, '$1');
}

function extractClass(source) {
  const match = source.match(/\b(class|interface|enum)\s+(\w+)(?:\s+extends\s+([\w.]+))?/);
  if (!match) return null;
  return {
    kind: match[1],
    name: match[2],
    extends: match[3] || '',
  };
}

function extractImports(source) {
  return [...source.matchAll(/^\s*import\s+([\w.*]+)\s*;/gm)].map((match) => match[1]);
}

function extractEndpoints(source) {
  const endpoints = [];
  const helpers = [
    ['GET', /\bdoGet\s*\(\s*([^),]+).*?\)/gs],
    ['POST', /\bdoPost\s*\(\s*([^),]+).*?\)/gs],
    ['PUT', /\bdoPut\s*\(\s*([^),]+).*?\)/gs],
    ['DELETE', /\bdoDelete\s*\(\s*([^),]+).*?\)/gs],
    ['PATCH', /\bdoPatch\s*\(\s*([^),]+).*?\)/gs],
    ['GET', /\.get\s*\(\s*([^),]+).*?\)/gs],
    ['POST', /\.post\s*\(\s*([^),]+).*?\)/gs],
    ['PUT', /\.put\s*\(\s*([^),]+).*?\)/gs],
    ['DELETE', /\.delete\s*\(\s*([^),]+).*?\)/gs],
    ['PATCH', /\.patch\s*\(\s*([^),]+).*?\)/gs],
  ];

  function endpointFromExpression(expression) {
    const trimmed = expression.trim();
    const literal = trimmed.match(/^["'`]([^"'`]+)["'`]$/)?.[1];
    if (literal) return literal;

    const stringParts = [...trimmed.matchAll(/["'`]([^"'`]+)["'`]/g)].map((match) => match[1]);
    if (stringParts.length === 0) return trimmed;
    if (stringParts.length === 1) {
      return stringParts[0].endsWith('/') ? `${stringParts[0]}{value}` : stringParts[0];
    }
    return stringParts.join('{value}');
  }

  function looksLikeEndpoint(value) {
    return /(^https?:\/\/)|({{)|(^\/)|(^api\/)|(^dashboard\/)|(^events\/)|\//i.test(value);
  }

  for (const [method, regex] of helpers) {
    for (const match of source.matchAll(regex)) {
      const raw = match[1].trim();
      const literal = endpointFromExpression(raw);
      if (!looksLikeEndpoint(literal)) continue;
      endpoints.push({
        method,
        expression: raw,
        endpoint: literal,
        normalized: normalizeEndpoint(literal),
      });
    }
  }
  return endpoints;
}

function extractTestMethods(source) {
  const tests = [];
  const regex = /@Test\s*(?:\(([\s\S]*?)\))?\s*(?:public|protected|private)?\s+void\s+(\w+)\s*\(/g;
  for (const match of source.matchAll(regex)) {
    const annotation = match[1] || '';
    tests.push({
      method: match[2],
      description: annotation.match(/description\s*=\s*"([^"]+)"/)?.[1] || '',
      priority: annotation.match(/priority\s*=\s*(\d+)/)?.[1] || '',
      dependsOnMethods: annotation.match(/dependsOnMethods\s*=\s*"([^"]+)"/)?.[1] || '',
      groups: annotation.match(/groups\s*=\s*\{?([^)}]+)\}?/)?.[1]?.replace(/["\s]/g, '') || '',
    });
  }
  return tests;
}

function extractMethods(source) {
  const methods = [];
  const regex = /(?:public|protected|private)\s+(?:static\s+)?(?:[\w<>\[\], ?]+)\s+(\w+)\s*\(/g;
  for (const match of source.matchAll(regex)) {
    if (!['if', 'for', 'while', 'switch', 'catch'].includes(match[1])) {
      methods.push(match[1]);
    }
  }
  return [...new Set(methods)];
}

function scanJava() {
  const javaFiles = walk(repoRoot, (filePath) => filePath.endsWith('.java'));
  return javaFiles.map((filePath) => {
    const source = readText(filePath);
    const code = stripComments(source);
    const classInfo = extractClass(code) || { kind: '', name: path.basename(filePath, '.java'), extends: '' };
    const imports = extractImports(code);
    const endpoints = extractEndpoints(code);
    const tests = extractTestMethods(code);
    const methods = extractMethods(code);
    const rel = relative(filePath);
    const isApiTest = /src\/test\/java\/.*\/tests\/api\//.test(rel) || classInfo.extends === 'BaseApiTest';
    const isUiTest = /src\/test\/java\//.test(rel) && !isApiTest;
    const isPageObject = /src\/main\/java\/.*\/pages\//.test(rel);
    const isUtility = /src\/main\/java\/.*\/utilities\//.test(rel);
    const isJira = /src\/main\/java\/.*\/jira\//.test(rel);

    return {
      file: rel,
      package: extractPackage(source),
      className: classInfo.name,
      kind: classInfo.kind,
      extends: classInfo.extends,
      module: inferModuleFromPath(filePath),
      role: isApiTest ? 'api-test' : isUiTest ? 'ui-test' : isPageObject ? 'page-object' : isUtility ? 'utility' : isJira ? 'jira-integration' : 'support',
      imports,
      tests,
      methods,
      endpoints,
      usesRestAssured: /RestAssured|RequestSpecification|io\.restassured/.test(source),
      usesSelenium: /WebDriver|By\.|ExpectedConditions|org\.openqa\.selenium/.test(source),
      usesTestNg: /@Test|org\.testng/.test(source),
    };
  });
}

function scanSuites() {
  const xmlFiles = walk(repoRoot, (filePath) => /(^|\/)testng.*\.xml$/.test(relative(filePath)) || /src\/test\/resource\/runners\/.*\.xml$/.test(relative(filePath)));
  return xmlFiles.map((filePath) => {
    const xml = readText(filePath);
    return {
      file: relative(filePath),
      suiteName: xml.match(/<suite[^>]*name="([^"]+)"/)?.[1] || '',
      classes: [...xml.matchAll(/<class\s+name="([^"]+)"/g)].map((match) => match[1]),
      includedMethods: [...xml.matchAll(/<include\s+name="([^"]+)"/g)].map((match) => match[1]),
    };
  });
}

function scanDocs() {
  const docs = walk(path.join(repoRoot, 'docs'), (filePath) => filePath.endsWith('.md'));
  return docs.map((filePath) => {
    const text = readText(filePath);
    const endpoints = [...text.matchAll(/`([^`]*(?:api|dashboard|events|remote-device-management)[^`]*)`/gi)]
      .map((match) => match[1])
      .filter((value) => /[A-Z]+\s+|api\/|dashboard\/|events\//i.test(value))
      .map((value) => ({
        endpoint: value.replace(/^(GET|POST|PUT|DELETE|PATCH)\s+/i, ''),
        method: value.match(/^(GET|POST|PUT|DELETE|PATCH)\s+/i)?.[1]?.toUpperCase() || '',
        normalized: normalizeEndpoint(value),
      }));
    return {
      file: relative(filePath),
      title: text.match(/^#\s+(.+)$/m)?.[1] || path.basename(filePath),
      endpoints,
    };
  });
}

function discoverPostmanFiles() {
  const repoCollections = walk(repoRoot, (filePath) => /postman_collection|Nova Assure.*\.json$/i.test(path.basename(filePath)));
  return [...new Set([...repoCollections, ...options.postmanFiles])].filter(exists);
}

function flattenPostmanItems(items, folder = [], results = []) {
  for (const item of items || []) {
    if (item.item) {
      flattenPostmanItems(item.item, folder.concat(item.name || ''), results);
    } else if (item.request) {
      const request = item.request;
      const rawUrl = typeof request.url === 'string' ? request.url : request.url?.raw || '';
      results.push({
        folder: folder.join(' / '),
        name: item.name || '',
        method: request.method || '',
        url: rawUrl,
        normalized: normalizeEndpoint(rawUrl),
        hasBody: Boolean(request.body),
        authType: request.auth?.type || '',
      });
    }
  }
  return results;
}

function scanPostman() {
  return discoverPostmanFiles().map((filePath) => {
    try {
      const collection = JSON.parse(readText(filePath));
      const requests = flattenPostmanItems(collection.item || []);
      return {
        file: relative(filePath).startsWith('..') ? filePath : relative(filePath),
        name: collection.info?.name || path.basename(filePath),
        schema: collection.info?.schema || '',
        variables: (collection.variable || []).map((variable) => variable.key),
        requestCount: requests.length,
        requests,
      };
    } catch (error) {
      return {
        file: relative(filePath),
        error: error.message,
        requests: [],
      };
    }
  });
}

function buildEndpointIndex(javaCatalog, docsCatalog, postmanCatalog) {
  const byEndpoint = new Map();

  function upsert(normalized) {
    if (!normalized) return null;
    if (!byEndpoint.has(normalized)) {
      byEndpoint.set(normalized, {
        endpoint: normalized,
        methods: new Set(),
        javaTests: [],
        postmanRequests: [],
        docs: [],
        modules: new Set(),
        tokens: endpointTokens(normalized),
      });
    }
    return byEndpoint.get(normalized);
  }

  for (const entry of javaCatalog) {
    for (const endpoint of entry.endpoints) {
      const target = upsert(endpoint.normalized);
      if (!target) continue;
      target.methods.add(endpoint.method);
      target.modules.add(entry.module);
      target.javaTests.push({
        file: entry.file,
        className: entry.className,
        role: entry.role,
        method: endpoint.method,
        expression: endpoint.expression,
      });
    }
  }

  for (const doc of docsCatalog) {
    for (const endpoint of doc.endpoints) {
      const target = upsert(endpoint.normalized);
      if (!target) continue;
      if (endpoint.method) target.methods.add(endpoint.method);
      target.docs.push({ file: doc.file, title: doc.title });
    }
  }

  for (const collection of postmanCatalog) {
    for (const request of collection.requests || []) {
      const target = upsert(request.normalized);
      if (!target) continue;
      if (request.method) target.methods.add(request.method);
      target.postmanRequests.push({
        collection: collection.name,
        folder: request.folder,
        name: request.name,
        method: request.method,
        url: request.url,
        hasBody: request.hasBody,
      });
    }
  }

  return [...byEndpoint.values()]
    .map((entry) => ({
      ...entry,
      methods: [...entry.methods].sort(),
      modules: [...entry.modules].sort(),
      existingAutomation: {
        javaTestCount: entry.javaTests.length,
        postmanRequestCount: entry.postmanRequests.length,
        docsCount: entry.docs.length,
      },
    }))
    .sort((a, b) => a.endpoint.localeCompare(b.endpoint));
}

function buildReusableAssets(javaCatalog) {
  return {
    apiCore: javaCatalog.filter((entry) => entry.role === 'support' && entry.usesRestAssured),
    apiTests: javaCatalog.filter((entry) => entry.role === 'api-test'),
    uiTests: javaCatalog.filter((entry) => entry.role === 'ui-test'),
    pageObjects: javaCatalog.filter((entry) => entry.role === 'page-object'),
    utilities: javaCatalog.filter((entry) => entry.role === 'utility'),
    jiraIntegration: javaCatalog.filter((entry) => entry.role === 'jira-integration'),
  };
}

function buildModuleIndex(javaCatalog, endpointIndex) {
  const modules = new Map();
  for (const entry of javaCatalog) {
    if (!modules.has(entry.module)) {
      modules.set(entry.module, {
        module: entry.module,
        javaClasses: [],
        apiTests: 0,
        uiTests: 0,
        pageObjects: 0,
        endpoints: new Set(),
      });
    }
    const moduleEntry = modules.get(entry.module);
    moduleEntry.javaClasses.push({ file: entry.file, className: entry.className, role: entry.role });
    if (entry.role === 'api-test') moduleEntry.apiTests += 1;
    if (entry.role === 'ui-test') moduleEntry.uiTests += 1;
    if (entry.role === 'page-object') moduleEntry.pageObjects += 1;
    for (const endpoint of entry.endpoints) moduleEntry.endpoints.add(endpoint.normalized);
  }

  for (const endpoint of endpointIndex) {
    for (const moduleName of endpoint.modules) {
      if (modules.has(moduleName)) modules.get(moduleName).endpoints.add(endpoint.endpoint);
    }
  }

  return [...modules.values()]
    .map((entry) => ({ ...entry, endpoints: [...entry.endpoints].filter(Boolean).sort() }))
    .sort((a, b) => a.module.localeCompare(b.module));
}

function capabilityScore(definition, text) {
  const value = text.toLowerCase();
  return definition.keywords.reduce((score, keyword) => {
    return score + (value.includes(keyword.toLowerCase()) ? 1 : 0);
  }, 0);
}

function inferCapabilitiesForText(text) {
  return capabilityDefinitions
    .map((definition) => ({ definition, score: capabilityScore(definition, text) }))
    .filter((entry) => entry.score > 0)
    .sort((a, b) => b.score - a.score)
    .map((entry) => entry.definition.id);
}

function buildCapabilityGraph(catalogParts) {
  const { javaCatalog, endpointIndex, docsCatalog, postmanCatalog, suites } = catalogParts;

  const capabilities = capabilityDefinitions.map((definition) => {
    const endpoints = endpointIndex.filter((endpoint) => {
      const text = [
        endpoint.endpoint,
        endpoint.tokens.join(' '),
        endpoint.methods.join(' '),
        endpoint.postmanRequests.map((request) => `${request.folder} ${request.name}`).join(' '),
      ].join(' ');
      return capabilityScore(definition, text) > 0;
    });

    const javaAssets = javaCatalog.filter((entry) => {
      const text = [
        entry.module,
        entry.file,
        entry.className,
        entry.role,
        entry.tests.map((test) => `${test.method} ${test.description}`).join(' '),
        entry.endpoints.map((endpoint) => endpoint.normalized).join(' '),
      ].join(' ');
      return capabilityScore(definition, text) > 0;
    });

    const docs = docsCatalog.filter((entry) => {
      const text = `${entry.file} ${entry.title} ${entry.endpoints.map((endpoint) => endpoint.normalized).join(' ')}`;
      return capabilityScore(definition, text) > 0;
    });

    const postmanRequests = [];
    for (const collection of postmanCatalog) {
      for (const request of collection.requests || []) {
        const text = `${request.folder} ${request.name} ${request.normalized}`;
        if (capabilityScore(definition, text) > 0) {
          postmanRequests.push({
            collection: collection.name,
            folder: request.folder,
            name: request.name,
            method: request.method,
            endpoint: request.normalized,
            hasBody: request.hasBody,
          });
        }
      }
    }

    const matchedSuites = suites.filter((suite) => {
      const text = `${suite.file} ${suite.suiteName} ${suite.classes.join(' ')}`;
      return definition.regressionSuites.includes(suite.file) || capabilityScore(definition, text) > 0;
    });

    return {
      id: definition.id,
      name: definition.name,
      owners: definition.owners,
      jiraModules: definition.jiraModules,
      relatedCapabilities: definition.relatedCapabilities,
      regressionSuites: definition.regressionSuites,
      endpoints: endpoints.map((endpoint) => ({
        endpoint: endpoint.endpoint,
        methods: endpoint.methods,
        javaTestCount: endpoint.existingAutomation.javaTestCount,
        postmanRequestCount: endpoint.existingAutomation.postmanRequestCount,
        docsCount: endpoint.existingAutomation.docsCount,
        primaryJavaClass: endpoint.javaTests[0]?.className || '',
        primaryJavaFile: endpoint.javaTests[0]?.file || '',
      })),
      automation: {
        apiTests: javaAssets
          .filter((entry) => entry.role === 'api-test')
          .map((entry) => ({ className: entry.className, file: entry.file, testCount: entry.tests.length })),
        uiTests: javaAssets
          .filter((entry) => entry.role === 'ui-test')
          .map((entry) => ({ className: entry.className, file: entry.file, testCount: entry.tests.length })),
        pageObjects: javaAssets
          .filter((entry) => entry.role === 'page-object')
          .map((entry) => ({ className: entry.className, file: entry.file })),
        utilities: javaAssets
          .filter((entry) => entry.role === 'utility' || entry.role === 'support')
          .map((entry) => ({ className: entry.className, file: entry.file, role: entry.role })),
      },
      postman: postmanRequests,
      docs: docs.map((entry) => ({ file: entry.file, title: entry.title })),
      testngSuites: matchedSuites.map((suite) => ({ file: suite.file, suiteName: suite.suiteName })),
      coverage: {
        endpointCount: endpoints.length,
        endpointsWithJavaTests: endpoints.filter((endpoint) => endpoint.existingAutomation.javaTestCount > 0).length,
        endpointsWithPostman: endpoints.filter((endpoint) => endpoint.existingAutomation.postmanRequestCount > 0).length,
        apiTestClassCount: javaAssets.filter((entry) => entry.role === 'api-test').length,
        uiTestClassCount: javaAssets.filter((entry) => entry.role === 'ui-test').length,
        pageObjectCount: javaAssets.filter((entry) => entry.role === 'page-object').length,
      },
    };
  });

  const edges = [];
  for (const capability of capabilities) {
    for (const related of capability.relatedCapabilities) {
      edges.push({ from: capability.id, to: related, type: 'related-capability' });
    }
    for (const endpoint of capability.endpoints) {
      edges.push({ from: capability.id, to: endpoint.endpoint, type: 'capability-endpoint' });
      if (endpoint.primaryJavaClass) {
        edges.push({ from: endpoint.endpoint, to: endpoint.primaryJavaClass, type: 'endpoint-java-test' });
      }
    }
    for (const pageObject of capability.automation.pageObjects) {
      edges.push({ from: capability.id, to: pageObject.className, type: 'capability-page-object' });
    }
    for (const suite of capability.testngSuites) {
      edges.push({ from: capability.id, to: suite.file, type: 'capability-regression-suite' });
    }
  }

  return {
    schemaVersion: '1.0',
    generatedAt: new Date().toISOString(),
    purpose: 'Business capability graph for AI QA agents. Query this before generating tests, selecting regression scope, or deciding reuse vs new automation.',
    capabilities,
    edges,
    agentLookupHints: {
      requirementEngineer: 'Map Jira/story text to capabilities[].jiraModules and capabilities[].keywords.',
      automationEngineer: 'Check capabilities[].automation and endpoints[].primaryJavaClass before generating new Java code.',
      executionEngineer: 'Use capabilities[].testngSuites and endpoints[].methods to choose Maven/TestNG or API execution.',
      validationEngineer: 'Use relatedCapabilities and edges to validate activity, alerts, exceptions, and status side effects.',
      bugEngineer: 'Use owners, relatedCapabilities, and coverage gaps to suggest priority and RCA area.',
    },
  };
}

function buildRegressionIntelligence(capabilityGraph) {
  return {
    schemaVersion: '1.0',
    generatedAt: new Date().toISOString(),
    rules: capabilityGraph.capabilities.map((capability) => ({
      capabilityId: capability.id,
      capability: capability.name,
      triggerTerms: capability.jiraModules.concat(capability.endpoints.map((endpoint) => endpoint.endpoint)),
      impactedCapabilities: [capability.id, ...capability.relatedCapabilities],
      recommendedSuites: capability.regressionSuites,
      highRiskWhen: [
        'No Java API coverage exists for a changed endpoint.',
        'A related capability has activity, alert, exception, report, or status side effects.',
        'A Postman request exists but no Rest Assured class exists.',
      ],
      coverageGaps: capability.endpoints
        .filter((endpoint) => endpoint.postmanRequestCount > 0 && endpoint.javaTestCount === 0)
        .map((endpoint) => ({
          endpoint: endpoint.endpoint,
          methods: endpoint.methods,
          reason: 'Postman coverage exists but Java REST Assured coverage is missing.',
        })),
    })),
  };
}

function buildSummary(catalog) {
  const lines = [];
  lines.push('# Automation Knowledge Catalog');
  lines.push('');
  lines.push(`Generated: ${catalog.generatedAt}`);
  lines.push(`Repository: ${catalog.repository.root}`);
  lines.push('');
  lines.push('## Counts');
  lines.push('');
  lines.push(`- Java classes: ${catalog.counts.javaClasses}`);
  lines.push(`- API test classes: ${catalog.counts.apiTestClasses}`);
  lines.push(`- UI test classes: ${catalog.counts.uiTestClasses}`);
  lines.push(`- Page objects: ${catalog.counts.pageObjects}`);
  lines.push(`- Utilities: ${catalog.counts.utilities}`);
  lines.push(`- TestNG suites: ${catalog.counts.testngSuites}`);
  lines.push(`- Postman collections: ${catalog.counts.postmanCollections}`);
  lines.push(`- Postman requests: ${catalog.counts.postmanRequests}`);
  lines.push(`- Unique endpoints: ${catalog.counts.uniqueEndpoints}`);
  lines.push(`- Business capabilities: ${catalog.counts.businessCapabilities}`);
  lines.push('');
  lines.push('## Business Capability Coverage');
  lines.push('');
  for (const capability of catalog.capabilityGraph.capabilities) {
    lines.push(`- ${capability.name}: ${capability.coverage.endpointCount} endpoints, ${capability.coverage.endpointsWithJavaTests} with Java tests, ${capability.coverage.endpointsWithPostman} with Postman`);
  }
  lines.push('');
  lines.push('## High Value Endpoint Coverage');
  lines.push('');
  for (const endpoint of catalog.endpoints
    .filter((entry) => /asset-status|exception|activity|alerts|requests|assets|trashCompactor|bin-fill|fillLevel/i.test(entry.endpoint))
    .slice(0, 40)) {
    lines.push(`- \`${endpoint.methods.join(',') || 'UNKNOWN'} ${endpoint.endpoint}\` - Java tests: ${endpoint.existingAutomation.javaTestCount}, Postman: ${endpoint.existingAutomation.postmanRequestCount}, Docs: ${endpoint.existingAutomation.docsCount}`);
  }
  lines.push('');
  lines.push('## Reuse Guidance');
  lines.push('');
  lines.push('- Search `catalog.json.endpoints` before generating any new API test.');
  lines.push('- Reuse `BaseApiTest` for REST Assured authentication and common HTTP methods.');
  lines.push('- Reuse page objects from `catalog.json.reusableAssets.pageObjects` for Selenium flows.');
  lines.push('- Prefer extending an existing module class when endpoint/module tokens overlap.');
  lines.push('- Feed this catalog into n8n before API discovery, response validation, and Codex code generation.');
  lines.push('');
  return `${lines.join('\n')}\n`;
}

function main() {
  fs.mkdirSync(options.outputDir, { recursive: true });

  const java = scanJava();
  const suites = scanSuites();
  const docs = scanDocs();
  const postmanCollections = scanPostman();
  const endpoints = buildEndpointIndex(java, docs, postmanCollections);
  const reusableAssets = buildReusableAssets(java);
  const modules = buildModuleIndex(java, endpoints);
  const capabilityGraph = buildCapabilityGraph({
    javaCatalog: java,
    endpointIndex: endpoints,
    docsCatalog: docs,
    postmanCatalog: postmanCollections,
    suites,
  });
  const regressionIntelligence = buildRegressionIntelligence(capabilityGraph);

  const catalog = {
    schemaVersion: '1.1',
    generatedAt: new Date().toISOString(),
    repository: {
      root: repoRoot,
      name: path.basename(repoRoot),
    },
    counts: {
      javaClasses: java.length,
      apiTestClasses: reusableAssets.apiTests.length,
      uiTestClasses: reusableAssets.uiTests.length,
      pageObjects: reusableAssets.pageObjects.length,
      utilities: reusableAssets.utilities.length,
      testngSuites: suites.length,
      postmanCollections: postmanCollections.length,
      postmanRequests: postmanCollections.reduce((sum, collection) => sum + (collection.requestCount || 0), 0),
      uniqueEndpoints: endpoints.length,
      businessCapabilities: capabilityGraph.capabilities.length,
    },
    modules,
    endpoints,
    reusableAssets,
    capabilityGraph,
    regressionIntelligence,
    testngSuites: suites,
    docs,
    postmanCollections,
    aiUsageContract: {
      purpose: 'Search this catalog before generating or editing automation so existing Java, Selenium, REST Assured, Postman, and docs coverage can be reused.',
      recommendedLookupOrder: [
        'Find endpoint match in endpoints[].',
        'Find business capability in capabilityGraph.capabilities[].',
        'Check endpoints[].javaTests for existing REST Assured coverage.',
        'Check reusableAssets.pageObjects and reusableAssets.uiTests for UI flow reuse.',
        'Check regressionIntelligence.rules[] before selecting impacted suites.',
        'Check testngSuites for executable suite placement.',
        'Only generate new code when no good reusable class exists.',
      ],
    },
  };

  const catalogPath = path.join(options.outputDir, 'catalog.json');
  const graphPath = path.join(options.outputDir, 'qa-graph.json');
  const regressionPath = path.join(options.outputDir, 'regression-intelligence.json');
  const summaryPath = path.join(options.outputDir, 'README.md');
  writeJson(catalogPath, catalog);
  writeJson(graphPath, capabilityGraph);
  writeJson(regressionPath, regressionIntelligence);
  fs.writeFileSync(summaryPath, buildSummary(catalog));

  console.log(`Automation knowledge catalog written to ${relative(catalogPath)}`);
  console.log(`QA graph written to ${relative(graphPath)}`);
  console.log(`Regression intelligence written to ${relative(regressionPath)}`);
  console.log(`Summary written to ${relative(summaryPath)}`);
  console.log(JSON.stringify(catalog.counts, null, 2));
}

main();
