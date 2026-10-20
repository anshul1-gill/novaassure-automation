# NovaAssure: Jira Xray + Jenkins + Bitbucket Setup Guide

This guide details the step-by-step setup for **Anshul and the DevOps/QA team** to connect Jira Cloud Xray with Jenkins and Bitbucket, ensuring automated test execution tracking on each release without manual updates.

---

## 1. Create Xray Test Repository Folder Structure

In Jira Cloud (`https://nova-assure.atlassian.net`, Project `NOV`):

1. Go to **Project Settings** -> **Apps** -> **Xray Settings** (or open **Testing Board** / **Test Repository** from the left sidebar).
2. Under **Test Repository**, click **+ Folder** to create the following 3-tier hierarchy:

```
📁 NOV Test Repository
├── 📁 Regression
│   ├── 📁 API
│   │   ├── Authentication
│   │   └── Customer Revamp
│   ├── 📁 Republic Platform
│   │   ├── Authentication & Navigation
│   │   ├── Administration (Access, Orgs, Customers)
│   │   ├── Groups & Custom Fields
│   │   ├── Sites, Geofences & Users
│   │   ├── Assets & Admin Assets
│   │   ├── Devices, Models & Maintenance
│   │   ├── Workflows (Alerts, Reports, Views)
│   │   ├── Operations (Requests, Support, Exceptions, Activity)
│   │   └── Templates & Map Markers
│   └── 📁 Core UI
│       ├── Customer Assets
│       └── Tracking Module
├── 📁 Smoke
│   ├── 📁 Smoke - API Authentication
│   ├── 📁 Smoke - Web Login & Session
│   ├── 📁 Smoke - RBAC Access Control
│   ├── 📁 Smoke - Portal Navigation
│   └── 📁 Smoke - Tracking Filters
└── 📁 UAT
    ├── 📁 End-to-End Customer Workflows
    └── 📁 Admin Provisioning Journeys
```

---

## 2. Generate Xray Cloud API Keys (OAuth 2.0)

Xray Cloud uses standard OAuth 2.0 Client Credentials:

1. In Jira, click the **Settings Gear (⚙)** -> **Apps** -> **Xray**.
2. Click **API Keys** on the left sidebar.
3. Click **Create API Key**.
4. Select the user (e.g. `Anshul Gill` or dedicated CI/automation service user).
5. Copy the **Client ID** and **Client Secret**.

> [!CAUTION]
> The Client Secret is only displayed once upon generation. Save it immediately into Jenkins Credentials. Never commit it to Bitbucket or share it in unencrypted channels.

---

## 3. Configure Jenkins Credentials

In your Jenkins dashboard:

1. Navigate to **Manage Jenkins** -> **Credentials** -> **System** -> **Global credentials (unrestricted)**.
2. Add the following four credentials:

| Credential Kind | ID (Must match exactly) | Description | Value |
| :--- | :--- | :--- | :--- |
| **Secret text** | `xray-client-id` | Xray Cloud Client ID | `<Your Xray Client ID>` |
| **Secret text** | `xray-client-secret` | Xray Cloud Client Secret | `<Your Xray Client Secret>` |
| **Secret text** | `novaassure-app-email` | App Login Email | `anshul.gill@ditstek.com` |
| **Secret text** | `novaassure-app-password` | App Login Password | `<Target Environment Password>` |

---

## 4. Create the Jenkins Pipeline Job

1. In Jenkins, click **New Item**.
2. Enter item name: `NovaAssure-Automation-Pipeline`.
3. Select **Pipeline** and click **OK**.
4. Under **General**, check **This project is parameterized** (parameters are defined in `Jenkinsfile`).
5. Under **Build Triggers**:
   - Check **Poll SCM** or **GitHub/Bitbucket Webhook trigger** as approved by your DevOps team.
6. Under **Pipeline**:
   - Definition: **Pipeline script from SCM**
   - SCM: **Git**
   - Repository URL: Your Bitbucket repository URL (e.g., `git@bitbucket.org:your-org/novaassure-automation.git`)
   - Credentials: Bitbucket deployment key / SSH credentials
   - Branch Specifier: `*/NovaAutomation-main` (or `*/release/*`, `*/main`)
   - Script Path: `Jenkinsfile`
7. Click **Save**.

---

## 5. How Automated Runs Work

When triggered (automatically on merge/release or manually via **Build with Parameters**):

```
Bitbucket Push / Release Tag
            │
            ▼
Jenkins Pipeline (Jenkinsfile)
            │
            ├─► 1. Check out code from Bitbucket
            ├─► 2. Compile Java 17 + Maven dependencies
            ├─► 3. Run TestNG suite in headless Chrome:
            │       mvn -B test -DsuiteXmlFile=${SUITE_XML_FILE} -Dheadless=true ...
            ├─► 4. Upload 'target/surefire-reports/testng-results.xml' to Xray Cloud:
            │       POST https://xray.cloud.getxray.app/api/v2/import/execution/testng?projectKey=NOV
            ├─► 5. Xray Cloud creates a Test Execution issue (e.g. NOV-1250)
            │      and updates test statuses under /Regression, /Smoke, or /UAT
            ├─► 6. Publish Extent HTML Report (reports/TestExecutionReport.html)
            └─► 7. Publish JUnit Test Trend & archive failure screenshots
```

---

## 6. Keeping the Coverage Spreadsheet Synchronized

To fulfill the requirement that:
> *"Spreadsheet remains useful for tracking test scope coverage without manual updates"*

Run the automated synchronization tool whenever tests are added or updated:

```bash
python3 scripts/sync-xray-matrix.py
```

### Generated Files:
1. **Spreadsheet CSV**: [`docs/XRAY_AUTOMATION_TRACKING_MATRIX.csv`](file:///Users/ditsdev/novaassure-automation/docs/XRAY_AUTOMATION_TRACKING_MATRIX.csv)
   - Open in Excel or import into Google Sheets.
   - Contains all **382 automated test scenarios**, mapped with:
     - Module & Feature
     - Xray Key
     - Scenario Description
     - Target Xray Folder
     - Suite Classification (Regression, Smoke, UAT)
     - Automation Status
     - Source Class and Method
2. **Repository Markdown Matrix**: [`docs/XRAY_AUTOMATION_TRACKING_MATRIX.md`](file:///Users/ditsdev/novaassure-automation/docs/XRAY_AUTOMATION_TRACKING_MATRIX.md)
   - Readily viewable in Bitbucket / Git.

---

## 7. Using the Xray MCP Server (AI Agent Integration)

Antigravity has been pre-configured with the Xray MCP server in [`.agents/mcp_config.json`](file:///Users/ditsdev/novaassure-automation/.agents/mcp_config.json).

You can ask the assistant:
- *"List all folders in Xray Test Repository"*
- *"Search automated tests in Xray for module Assets"*
- *"Create an automated test in Xray for Republic Geofences under /Regression/Republic Platform"*
- *"Upload the latest testng-results.xml to Xray for Test Plan NOV-1500"*
