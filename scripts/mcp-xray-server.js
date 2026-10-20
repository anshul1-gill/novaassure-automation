#!/usr/bin/env node

/**
 * Xray & Jira Cloud MCP (Model Context Protocol) Server.
 * Exposes tools for managing Xray Test Repository folders, creating clean test cases,
 * querying tests, and importing TestNG execution results.
 *
 * Security First: Uses zero external npm packages; credentials read only from environment.
 */

const https = require('https');
const readline = require('readline');
const fs = require('fs');
const path = require('path');

function loadFallbackProps() {
  const props = {};
  const paths = [
    path.join(__dirname, '..', '.env'),
    path.join(__dirname, '..', 'src', 'test', 'resources', 'config', 'config.properties')
  ];
  for (const p of paths) {
    if (fs.existsSync(p)) {
      const lines = fs.readFileSync(p, 'utf-8').split('\n');
      for (const line of lines) {
        const trimmed = line.trim();
        if (trimmed && !trimmed.startsWith('#') && trimmed.includes('=')) {
          const idx = trimmed.indexOf('=');
          const k = trimmed.substring(0, idx).trim();
          const v = trimmed.substring(idx + 1).trim();
          props[k] = v;
        }
      }
    }
  }
  return props;
}

const fallback = loadFallbackProps();
const JIRA_BASE_URL = (process.env.JIRA_BASE_URL || fallback['NOVAASSURE_JIRA_BASE_URL'] || fallback['jira.baseUrl'] || 'https://nova-assure.atlassian.net').replace(/\/$/, '');
const JIRA_EMAIL = process.env.JIRA_EMAIL || process.env.NOVAASSURE_JIRA_EMAIL || fallback['NOVAASSURE_JIRA_EMAIL'] || fallback['jira.email'] || '';
const JIRA_API_TOKEN = process.env.JIRA_API_TOKEN || process.env.NOVAASSURE_JIRA_API_TOKEN || fallback['NOVAASSURE_JIRA_API_TOKEN'] || fallback['jira.apiToken'] || '';
const XRAY_CLIENT_ID = process.env.XRAY_CLIENT_ID || fallback['XRAY_CLIENT_ID'] || '';
const XRAY_CLIENT_SECRET = process.env.XRAY_CLIENT_SECRET || fallback['XRAY_CLIENT_SECRET'] || '';
const PROJECT_KEY = process.env.XRAY_PROJECT_KEY || fallback['NOVAASSURE_JIRA_PROJECT_KEY'] || fallback['jira.projectKey'] || 'NOV';
const XRAY_HOST = 'xray.cloud.getxray.app';

let cachedToken = null;
let tokenExpiresAt = 0;

// Helper: HTTP request wrapper
function makeRequest(options, postData = null) {
  return new Promise((resolve, reject) => {
    const req = https.request(options, (res) => {
      let data = '';
      res.on('data', (chunk) => { data += chunk; });
      res.on('end', () => {
        resolve({ statusCode: res.statusCode, data });
      });
    });
    req.on('error', (err) => { reject(err); });
    if (postData) {
      req.write(postData);
    }
    req.end();
  });
}

// Authenticate with Xray Cloud OAuth 2.0
async function getXrayToken() {
  const now = Date.now();
  if (cachedToken && now < tokenExpiresAt) {
    return cachedToken;
  }
  if (!XRAY_CLIENT_ID || !XRAY_CLIENT_SECRET) {
    throw new Error('XRAY_CLIENT_ID or XRAY_CLIENT_SECRET not configured in environment.');
  }

  const postBody = JSON.stringify({
    client_id: XRAY_CLIENT_ID.trim(),
    client_secret: XRAY_CLIENT_SECRET.trim()
  });

  const res = await makeRequest({
    hostname: XRAY_HOST,
    path: '/api/v2/authenticate',
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Content-Length': Buffer.byteLength(postBody)
    }
  }, postBody);

  if (res.statusCode !== 200) {
    throw new Error(`Xray auth failed with status ${res.statusCode}: ${res.data}`);
  }

  cachedToken = res.data.replace(/"/g, '').trim();
  tokenExpiresAt = now + (23 * 60 * 60 * 1000); // 23h validity
  return cachedToken;
}

// Jira Cloud API helper with Basic Auth
async function callJiraApi(apiPath, method = 'GET', body = null) {
  if (!JIRA_EMAIL || !JIRA_API_TOKEN) {
    throw new Error('JIRA_EMAIL or JIRA_API_TOKEN is not configured.');
  }
  const urlObj = new URL(JIRA_BASE_URL + apiPath);
  const authHeader = 'Basic ' + Buffer.from(`${JIRA_EMAIL}:${JIRA_API_TOKEN}`).toString('base64');

  const headers = {
    'Authorization': authHeader,
    'Accept': 'application/json',
    'Content-Type': 'application/json'
  };

  const payload = body ? JSON.stringify(body) : null;
  if (payload) {
    headers['Content-Length'] = Buffer.byteLength(payload);
  }

  const res = await makeRequest({
    hostname: urlObj.hostname,
    port: urlObj.port || 443,
    path: urlObj.pathname + urlObj.search,
    method: method,
    headers: headers
  }, payload);

  return res;
}

// Tool definitions
const TOOLS = [
  {
    name: 'xray_list_folders',
    description: 'Returns the established Xray Test Repository folder hierarchy for NovaAssure (covering Regression, Smoke, and UAT).',
    inputSchema: {
      type: 'object',
      properties: {
        suite_type: {
          type: 'string',
          enum: ['all', 'regression', 'smoke', 'uat'],
          description: 'Filter folders by suite type. Defaults to all.'
        }
      }
    }
  },
  {
    name: 'xray_search_tests',
    description: 'Searches for existing Test issues in Jira using JQL.',
    inputSchema: {
      type: 'object',
      properties: {
        jql: {
          type: 'string',
          description: 'JQL search query, e.g., project = NOV AND issuetype = Test'
        },
        maxResults: {
          type: 'number',
          description: 'Maximum results to return (default 25).'
        }
      }
    }
  },
  {
    name: 'xray_create_test',
    description: 'Creates a clean automated Test issue in Jira Cloud under Project NOV with folder tagging.',
    inputSchema: {
      type: 'object',
      properties: {
        summary: { type: 'string', description: 'Clean title of the test case' },
        description: { type: 'string', description: 'Test scenario details, pre-conditions, and expected behavior' },
        folder: { type: 'string', description: 'Target Xray folder, e.g., /Regression/Republic Platform' },
        suite: { type: 'string', enum: ['Regression', 'Smoke', 'UAT'], description: 'Suite classification' },
        linkedStory: { type: 'string', description: 'Optional Jira story key to link, e.g., NOV-120' }
      },
      required: ['summary']
    }
  },
  {
    name: 'xray_import_results',
    description: 'Uploads TestNG results (testng-results.xml) to Xray Cloud to update Test Executions automatically.',
    inputSchema: {
      type: 'object',
      properties: {
        resultsPath: { type: 'string', description: 'Path to testng-results.xml (defaults to target/surefire-reports/testng-results.xml)' },
        testPlanKey: { type: 'string', description: 'Optional Jira Xray Test Plan Key (e.g. NOV-1500)' },
        fixVersion: { type: 'string', description: 'Release / Fix Version' }
      }
    }
  }
];

// Tool handlers
async function handleToolCall(name, args) {
  if (name === 'xray_list_folders') {
    const filter = (args.suite_type || 'all').toLowerCase();
    const tree = {
      project: PROJECT_KEY,
      structure: {
        "/Regression": {
          description: "Full release regression test coverage",
          subfolders: [
            "/Regression/API/Authentication",
            "/Regression/API/Customer Revamp",
            "/Regression/Republic Platform/Authentication & Navigation",
            "/Regression/Republic Platform/Administration (Access, Orgs, Customers)",
            "/Regression/Republic Platform/Groups & Custom Fields",
            "/Regression/Republic Platform/Sites, Geofences & Users",
            "/Regression/Republic Platform/Assets & Admin Assets",
            "/Regression/Republic Platform/Devices, Models & Maintenance",
            "/Regression/Republic Platform/Workflows (Alerts, Reports, Views)",
            "/Regression/Republic Platform/Operations (Requests, Support, Exceptions, Activity)",
            "/Regression/Republic Platform/Templates & Map Markers",
            "/Regression/Core UI/Customer Assets",
            "/Regression/Core UI/Tracking Module"
          ]
        },
        "/Smoke": {
          description: "Fast smoke gate executed on PR merges and deploy triggers",
          subfolders: [
            "/Smoke/Smoke - API Authentication",
            "/Smoke/Smoke - Web Login & Session",
            "/Smoke/Smoke - RBAC Access Control",
            "/Smoke/Smoke - Portal Navigation",
            "/Smoke/Smoke - Tracking Filters"
          ]
        },
        "/UAT": {
          description: "User acceptance tests and business scenario journeys",
          subfolders: [
            "/UAT/End-to-End Customer Workflows",
            "/UAT/Admin Provisioning Journeys"
          ]
        }
      }
    };

    if (filter === 'regression') return { structure: { "/Regression": tree.structure["/Regression"] } };
    if (filter === 'smoke') return { structure: { "/Smoke": tree.structure["/Smoke"] } };
    if (filter === 'uat') return { structure: { "/UAT": tree.structure["/UAT"] } };
    return tree;
  }

  if (name === 'xray_search_tests') {
    const jql = args.jql || `project = ${PROJECT_KEY} AND issuetype = Test ORDER BY created DESC`;
    const maxResults = args.maxResults || 25;
    const res = await callJiraApi(`/rest/api/3/search/jql?jql=${encodeURIComponent(jql)}&maxResults=${maxResults}`);
    return JSON.parse(res.data);
  }

  if (name === 'xray_create_test') {
    const folderLabel = args.folder ? args.folder.replace(/[\/\s&]+/g, '-').replace(/^-|-$/g, '') : 'Regression';
    const suiteLabel = args.suite || 'Regression';

    const issuePayload = {
      fields: {
        project: { key: PROJECT_KEY },
        summary: args.summary,
        description: `${args.description || ''}\n\n*Xray Folder:* ${args.folder || '/Regression'}\n*Suite:* ${suiteLabel}`,
        issuetype: { name: 'Test' },
        labels: [suiteLabel, folderLabel, 'automated']
      }
    };

    const res = await callJiraApi('/rest/api/2/issue', 'POST', issuePayload);
    const parsed = JSON.parse(res.data);

    if (res.statusCode === 201 && args.linkedStory && parsed.key) {
      // Link to story
      try {
        await callJiraApi('/rest/api/2/issueLink', 'POST', {
          type: { name: 'Relates' },
          inwardIssue: { key: parsed.key },
          outwardIssue: { key: args.linkedStory.trim() }
        });
      } catch (e) {}
    }

    return parsed;
  }

  if (name === 'xray_import_results') {
    const filePath = path.resolve(args.resultsPath || 'target/surefire-reports/testng-results.xml');
    if (!fs.existsSync(filePath)) {
      throw new Error(`File not found: ${filePath}`);
    }

    const token = await getXrayToken();
    const xmlContent = fs.readFileSync(filePath);

    let query = `?projectKey=${PROJECT_KEY}`;
    if (args.testPlanKey) query += `&testPlanKey=${encodeURIComponent(args.testPlanKey)}`;
    if (args.fixVersion) query += `&fixVersion=${encodeURIComponent(args.fixVersion)}`;

    const res = await makeRequest({
      hostname: XRAY_HOST,
      path: `/api/v2/import/execution/testng${query}`,
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'text/xml',
        'Content-Length': xmlContent.length
      }
    }, xmlContent);

    return {
      statusCode: res.statusCode,
      response: res.data
    };
  }

  throw new Error(`Unknown tool: ${name}`);
}

// Setup JSON-RPC over stdio
const rl = readline.createInterface({
  input: process.stdin,
  output: process.stdout,
  terminal: false
});

rl.on('line', async (line) => {
  if (!line.trim()) return;
  try {
    const request = JSON.parse(line);
    const { id, method, params } = request;

    if (method === 'initialize') {
      const response = {
        jsonrpc: '2.0',
        id: id,
        result: {
          protocolVersion: '2024-11-05',
          capabilities: { tools: {} },
          serverInfo: { name: 'xray-jira-mcp-server', version: '1.0.0' }
        }
      };
      process.stdout.write(JSON.stringify(response) + '\n');
      return;
    }

    if (method === 'tools/list') {
      const response = {
        jsonrpc: '2.0',
        id: id,
        result: { tools: TOOLS }
      };
      process.stdout.write(JSON.stringify(response) + '\n');
      return;
    }

    if (method === 'tools/call') {
      try {
        const result = await handleToolCall(params.name, params.arguments || {});
        const response = {
          jsonrpc: '2.0',
          id: id,
          result: {
            content: [
              { type: 'text', text: JSON.stringify(result, null, 2) }
            ]
          }
        };
        process.stdout.write(JSON.stringify(response) + '\n');
      } catch (toolError) {
        const errorResponse = {
          jsonrpc: '2.0',
          id: id,
          error: { code: -32603, message: toolError.message }
        };
        process.stdout.write(JSON.stringify(errorResponse) + '\n');
      }
      return;
    }

    // Default response for unhandled method
    process.stdout.write(JSON.stringify({
      jsonrpc: '2.0',
      id: id,
      error: { code: -32601, message: `Method not found: ${method}` }
    }) + '\n');
  } catch (err) {
    // Malformed JSON
  }
});
