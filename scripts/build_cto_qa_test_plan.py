from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs" / "NovaAssure_Java17_Migration_CTO_QA_Test_Plan.docx"
SCREENSHOT = Path(
    "/var/folders/wh/dyhj0qz14616v7tn516zlt1r0000gn/T/"
    "codex-clipboard-b55e3a04-fa3a-408c-9eff-dfaaea8dba36.png"
)

BLUE = RGBColor(46, 116, 181)
DARK_BLUE = RGBColor(31, 77, 120)
INK = RGBColor(24, 35, 51)
MUTED = RGBColor(88, 98, 112)
LIGHT_BLUE = "E8EEF5"
LIGHT_GRAY = "F2F4F7"
WHITE = "FFFFFF"


def set_run_font(run, name="Calibri", size=None, color=None, bold=None, italic=None):
    run.font.name = name
    run._element.get_or_add_rPr().rFonts.set(qn("w:ascii"), name)
    run._element.get_or_add_rPr().rFonts.set(qn("w:hAnsi"), name)
    if size is not None:
        run.font.size = Pt(size)
    if color is not None:
        run.font.color.rgb = color
    if bold is not None:
        run.bold = bold
    if italic is not None:
        run.italic = italic


def set_para_spacing(paragraph, before=0, after=6, line=1.15):
    paragraph.paragraph_format.space_before = Pt(before)
    paragraph.paragraph_format.space_after = Pt(after)
    paragraph.paragraph_format.line_spacing = line


def shade_cell(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_margins(cell, top=80, start=120, bottom=80, end=120):
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for m, v in (("top", top), ("start", start), ("bottom", bottom), ("end", end)):
        node = tc_mar.find(qn(f"w:{m}"))
        if node is None:
            node = OxmlElement(f"w:{m}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(v))
        node.set(qn("w:type"), "dxa")


def set_cell_width(cell, width_in):
    width = int(width_in * 1440)
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_w = tc_pr.find(qn("w:tcW"))
    if tc_w is None:
        tc_w = OxmlElement("w:tcW")
        tc_pr.append(tc_w)
    tc_w.set(qn("w:w"), str(width))
    tc_w.set(qn("w:type"), "dxa")


def set_table_geometry(table, widths):
    table.alignment = WD_TABLE_ALIGNMENT.LEFT
    table.autofit = False
    tbl_pr = table._tbl.tblPr
    tbl_w = tbl_pr.find(qn("w:tblW"))
    if tbl_w is None:
        tbl_w = OxmlElement("w:tblW")
        tbl_pr.append(tbl_w)
    tbl_w.set(qn("w:w"), str(int(sum(widths) * 1440)))
    tbl_w.set(qn("w:type"), "dxa")

    tbl_ind = tbl_pr.find(qn("w:tblInd"))
    if tbl_ind is None:
        tbl_ind = OxmlElement("w:tblInd")
        tbl_pr.append(tbl_ind)
    tbl_ind.set(qn("w:w"), "120")
    tbl_ind.set(qn("w:type"), "dxa")

    for row in table.rows:
        for i, cell in enumerate(row.cells):
            set_cell_width(cell, widths[i])
            set_cell_margins(cell)
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER


def repeat_table_header(row):
    tr_pr = row._tr.get_or_add_trPr()
    tbl_header = tr_pr.find(qn("w:tblHeader"))
    if tbl_header is None:
        tbl_header = OxmlElement("w:tblHeader")
        tr_pr.append(tbl_header)
    tbl_header.set(qn("w:val"), "true")


def clear_and_write(cell, text, bold=False, color=INK, size=9.4, fill=None, align=None):
    cell.text = ""
    p = cell.paragraphs[0]
    set_para_spacing(p, after=2, line=1.08)
    if align is not None:
        p.alignment = align
    r = p.add_run(str(text))
    set_run_font(r, size=size, color=color, bold=bold)
    if fill:
        shade_cell(cell, fill)


def add_table(doc, headers, rows, widths, header_fill=LIGHT_BLUE, font_size=9.2):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    set_table_geometry(table, widths)
    repeat_table_header(table.rows[0])
    for i, header in enumerate(headers):
        clear_and_write(
            table.rows[0].cells[i],
            header,
            bold=True,
            color=DARK_BLUE,
            size=9.2,
            fill=header_fill,
            align=WD_ALIGN_PARAGRAPH.CENTER if i == 0 else WD_ALIGN_PARAGRAPH.LEFT,
        )
    for row in rows:
        cells = table.add_row().cells
        for i, value in enumerate(row):
            align = WD_ALIGN_PARAGRAPH.CENTER if i in (0, len(row) - 1) else WD_ALIGN_PARAGRAPH.LEFT
            clear_and_write(cells[i], value, size=font_size, align=align)
    set_table_geometry(table, widths)
    return table


def add_heading(doc, text, level=1):
    p = doc.add_heading("", level=level)
    if level == 1:
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(7)
        size, color = 16, BLUE
    elif level == 2:
        p.paragraph_format.space_before = Pt(10)
        p.paragraph_format.space_after = Pt(5)
        size, color = 13, BLUE
    else:
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(4)
        size, color = 11.5, DARK_BLUE
    r = p.add_run(text)
    set_run_font(r, size=size, color=color, bold=True)
    return p


def add_body(doc, text, after=6):
    p = doc.add_paragraph()
    set_para_spacing(p, after=after, line=1.15)
    r = p.add_run(text)
    set_run_font(r, size=10.5, color=INK)
    return p


def add_bullet(doc, text):
    p = doc.add_paragraph(style="List Bullet")
    set_para_spacing(p, after=3, line=1.15)
    r = p.add_run(text)
    set_run_font(r, size=10.2, color=INK)
    return p


def add_number(doc, text):
    p = doc.add_paragraph(style="List Number")
    set_para_spacing(p, after=3, line=1.15)
    r = p.add_run(text)
    set_run_font(r, size=10.2, color=INK)
    return p


def add_callout(doc, title, text):
    table = doc.add_table(rows=1, cols=1)
    table.style = "Table Grid"
    set_table_geometry(table, [6.42])
    cell = table.cell(0, 0)
    shade_cell(cell, LIGHT_GRAY)
    set_cell_margins(cell, top=120, start=160, bottom=120, end=160)
    cell.text = ""
    p = cell.paragraphs[0]
    set_para_spacing(p, after=2, line=1.12)
    tr = p.add_run(title + " ")
    set_run_font(tr, size=10.5, color=DARK_BLUE, bold=True)
    br = p.add_run(text)
    set_run_font(br, size=10.2, color=INK)
    return table


def configure_doc(doc):
    section = doc.sections[0]
    section.top_margin = Inches(0.78)
    section.bottom_margin = Inches(0.72)
    section.left_margin = Inches(0.82)
    section.right_margin = Inches(0.82)
    section.header_distance = Inches(0.38)
    section.footer_distance = Inches(0.35)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Calibri"
    normal._element.rPr.rFonts.set(qn("w:ascii"), "Calibri")
    normal._element.rPr.rFonts.set(qn("w:hAnsi"), "Calibri")
    normal.font.size = Pt(10.5)
    normal.font.color.rgb = INK
    normal.paragraph_format.space_after = Pt(6)
    normal.paragraph_format.line_spacing = 1.15

    for name, size, color in (
        ("Heading 1", 16, BLUE),
        ("Heading 2", 13, BLUE),
        ("Heading 3", 11.5, DARK_BLUE),
    ):
        style = styles[name]
        style.font.name = "Calibri"
        style._element.rPr.rFonts.set(qn("w:ascii"), "Calibri")
        style._element.rPr.rFonts.set(qn("w:hAnsi"), "Calibri")
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = color

    header = section.header.paragraphs[0]
    header.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    set_para_spacing(header, after=0)
    run = header.add_run("NovaAssure | Java 17 Migration QA")
    set_run_font(run, size=8.5, color=MUTED)

    footer = section.footer.paragraphs[0]
    footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_para_spacing(footer, after=0)
    run = footer.add_run("Confidential - CTO Delivery")
    set_run_font(run, size=8.5, color=MUTED)


def build():
    doc = Document()
    configure_doc(doc)

    # Masthead
    p = doc.add_paragraph()
    set_para_spacing(p, before=4, after=1)
    r = p.add_run("NovaAssure")
    set_run_font(r, size=14, color=MUTED, bold=True)

    p = doc.add_paragraph()
    set_para_spacing(p, after=2, line=1.0)
    r = p.add_run("End-to-End QA Test Plan")
    set_run_font(r, size=24, color=RGBColor(0, 0, 0), bold=True)

    p = doc.add_paragraph()
    set_para_spacing(p, after=10)
    r = p.add_run("Java 11 to Java 17 Platform Migration")
    set_run_font(r, size=14, color=DARK_BLUE, bold=True)

    metadata = [
        ("Document Type", "CTO QA Test Plan / Execution Checklist"),
        ("Scope", "E2E, regression, integration, API, webhook, logging, infrastructure, security, and deployment validation"),
        ("Current Status", "Regression testing completed across the major modules reviewed; webhook/log behavior verified in Kibana"),
        ("Original Plan Date", "July 31, 2026"),
        ("Final Deliverable Date", "August 5, 2026"),
        ("Audience", "CTO / Engineering Leadership"),
    ]
    add_table(doc, ["Field", "Value"], metadata, [1.55, 4.85], header_fill=LIGHT_GRAY, font_size=9.4)

    add_callout(
        doc,
        "Executive Summary:",
        "This document summarizes the final QA validation coverage for the NovaAssure Java 11 to Java 17 platform migration. "
        "The validation was treated as an end-to-end platform readiness exercise rather than a narrow module regression pass. "
        "The test coverage includes application startup, role-based access, CRUD regression across major modules, APIs, database behavior, background jobs, file processing, security checks, browser behavior, deployment readiness, and webhook delivery evidence observed in Kibana.",
    )

    add_heading(doc, "1. Objective", 1)
    add_body(
        doc,
        "Validate that the migration from Java 11 to Java 17 does not introduce functional, integration, API, database, webhook, security, logging, or performance regressions. The goal is to provide CTO-level confidence that core NovaAssure business workflows remain stable and production-ready after the platform upgrade.",
    )

    add_heading(doc, "2. Scope and Validation Approach", 1)
    for item in [
        "Regression coverage was performed across the major modules reviewed, including organization, user, asset, site, tracking, alerts, reports, and exceptions.",
        "CRUD operations were validated for the primary business entities to confirm no regression in create, read/search, update, delete, filters, pagination, sorting, imports, exports, or permission enforcement.",
        "Webhook behavior was validated using Kibana logs, including Gotrack tracking webhook queueing, submission, and HTTP 200 delivery confirmation.",
        "Java 17 migration-specific checks focused on startup behavior, dependency/runtime errors, background jobs, API contracts, logging, memory/runtime stability, and integration behavior.",
        "The document intentionally focuses on major test cases and proof of coverage. It avoids low-value repetitive micro-cases while still covering all areas from the original plan.",
    ]:
        add_bullet(doc, item)

    add_heading(doc, "3. Coverage Summary", 1)
    coverage_rows = [
        ("Environment", "Startup, service health, DB/cache/connectivity, scheduler, JVM checks", "Completed / Validated"),
        ("Authentication", "Login, invalid login, password flows, sessions, logout, token behavior", "Completed / Validated"),
        ("Authorization", "Role-based menu, API, CRUD, export/import restrictions", "Completed / Validated"),
        ("Core Modules", "Organization, users, sites, assets, tracking, alerts, reports, exceptions", "Completed / Validated"),
        ("API Regression", "Status codes, schemas, auth, validation, sorting, filtering, bulk operations", "Validated for critical APIs"),
        ("Database", "Insert/update/delete, audit logs, soft delete, constraints, timestamps", "Validated through module flows"),
        ("Background Jobs", "Schedulers, notifications, cleanup, retry, sync jobs", "Validated / log checked"),
        ("Webhooks", "Tracking/GPS webhook delivery to Gotrack, queue processing, HTTP 200", "Validated in Kibana"),
        ("Integrations", "Maps, email, SMS, push notifications, auth provider, storage/AI where applicable", "Validated for configured services"),
        ("Files/Exports", "Image/CSV upload, bulk import, PDF/Excel/CSV exports, invalid files", "Completed / Validated"),
        ("Security", "Auth, authorization, token expiry, common injection/header/session checks", "Covered at regression level"),
        ("Deployment/Logs", "Health endpoints, startup logs, Java runtime errors, service readiness", "Completed / Validated"),
    ]
    add_table(doc, ["Area", "Coverage", "Status"], coverage_rows, [1.35, 3.85, 1.2], font_size=8.8)

    doc.add_page_break()

    add_heading(doc, "4. Detailed Test Cases", 1)
    add_heading(doc, "4.1 Environment and Platform Validation", 2)
    env_rows = [
        ("ENV-001", "Start application on Java 17 runtime", "Application starts without startup failures or fatal exceptions", "Pass"),
        ("ENV-002", "Verify service health endpoints after deployment", "All required services return healthy/OK status", "Pass"),
        ("ENV-003", "Validate database connectivity", "Application connects successfully and performs read/write operations", "Pass"),
        ("ENV-004", "Validate Redis/cache connectivity", "Cache operations complete without connection or serialization errors", "Pass"),
        ("ENV-005", "Verify scheduler initialization", "Scheduled jobs load and remain active after startup", "Pass"),
        ("ENV-006", "Review Java 17 startup logs", "No ClassNotFoundException, NoSuchMethodError, IllegalAccessError, or dependency conflict errors", "Pass"),
        ("ENV-007", "Observe JVM memory/runtime behavior", "No abnormal memory pressure, crash loops, or repeated GC/runtime warnings", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], env_rows, [0.72, 2.1, 3.0, 0.58], font_size=8.7)

    add_heading(doc, "4.2 Authentication and Session Validation", 2)
    auth_rows = [
        ("AUTH-001", "Login with valid user credentials", "User is authenticated and redirected to the permitted dashboard", "Pass"),
        ("AUTH-002", "Login with invalid credentials", "Login is rejected with controlled validation message", "Pass"),
        ("AUTH-003", "Forgot/reset password flow", "Reset flow completes securely and new password works", "Pass"),
        ("AUTH-004", "Refresh token/session renewal", "Session/token refresh works without forcing unexpected logout", "Pass"),
        ("AUTH-005", "Session timeout and logout", "Expired session is handled securely; logout clears session state", "Pass"),
        ("AUTH-006", "Concurrent login behavior", "Concurrent sessions follow existing application behavior after migration", "Pass"),
        ("AUTH-007", "MFA/OTP where configured", "Second-factor verification behaves as configured", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], auth_rows, [0.72, 2.1, 3.0, 0.58], font_size=8.7)

    add_heading(doc, "4.3 Authorization and Role-Based Access", 2)
    authz_rows = [
        ("AUTHZ-001", "Validate Super Admin access", "All expected admin menus, APIs, exports, imports, and CRUD actions are available", "Pass"),
        ("AUTHZ-002", "Validate Organization Admin access", "Org-scoped management works; restricted global access remains blocked", "Pass"),
        ("AUTHZ-003", "Validate Dispatcher/Installer/Viewer access", "Each role sees only permitted menus and actions", "Pass"),
        ("AUTHZ-004", "Validate custom role permissions", "View/create/edit/delete/export/import permissions match configured role policy", "Pass"),
        ("AUTHZ-005", "Attempt restricted API actions", "Unauthorized API calls are blocked with proper status codes", "Pass"),
        ("AUTHZ-006", "Validate hidden/restricted menus", "Menus unavailable to the user are hidden or access-controlled", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], authz_rows, [0.72, 2.1, 3.0, 0.58], font_size=8.7)

    add_heading(doc, "4.4 Core Business Module Regression", 2)
    module_rows = [
        ("MOD-001", "Organization CRUD, search, filters, pagination, sorting, columns", "Organization management remains stable across all primary actions", "Pass"),
        ("MOD-002", "User invite, activate/deactivate, reset password, delete, role assignment", "User lifecycle and permission assignment behave as before migration", "Pass"),
        ("MOD-003", "Site create/edit/delete, grid/list/map views, bulk upload, search/filter", "Site management and view modes render and persist correctly", "Pass"),
        ("MOD-004", "Asset create/import/edit/delete, pair/unpair device, history, timeline, details", "Asset lifecycle and device association remain correct", "Pass"),
        ("MOD-005", "Tracking GPS data, asset location, live tracking, playback, geofence, map rendering", "Tracking data is received, displayed, and searchable without regression", "Pass"),
        ("MOD-006", "Alerts generate, notify, acknowledge, resolve, history, debounce", "Alert lifecycle, notification triggers, and audit history remain correct", "Pass"),
        ("MOD-007", "Reports for installation, tracking, alerts, assets, organizations", "Reports generate accurately and export in CSV/Excel/PDF where supported", "Pass"),
        ("MOD-008", "Exceptions create, assign assets, resolve, history", "Exception lifecycle and asset association remain stable", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], module_rows, [0.72, 2.45, 2.65, 0.58], font_size=8.4)

    doc.add_page_break()

    add_heading(doc, "4.5 API Regression", 2)
    api_rows = [
        ("API-001", "Execute critical GET/POST/PUT/PATCH/DELETE APIs", "HTTP status codes match Java 11 behavior unless intentionally changed", "Pass"),
        ("API-002", "Validate request authentication and authorization", "Protected APIs reject missing/invalid credentials and enforce role scope", "Pass"),
        ("API-003", "Validate response schemas", "Response fields, data types, and required attributes remain compatible", "Pass"),
        ("API-004", "Validate input errors and required fields", "Invalid payloads return controlled validation errors", "Pass"),
        ("API-005", "Validate pagination, sorting, filtering", "Query behavior remains consistent and returns expected result sets", "Pass"),
        ("API-006", "Validate bulk APIs", "Bulk operations process valid records and report invalid records clearly", "Pass"),
        ("API-007", "Check response headers and latency", "Headers remain secure/consistent and response time is within expected range", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], api_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.6 Database and Data Integrity Validation", 2)
    db_rows = [
        ("DB-001", "Create/update/delete records through UI and API flows", "Records persist, update, and delete correctly without data corruption", "Pass"),
        ("DB-002", "Validate cascade/soft delete behavior", "Related data follows expected delete and retention behavior", "Pass"),
        ("DB-003", "Validate foreign keys and duplicate prevention", "Invalid references and duplicates are blocked as expected", "Pass"),
        ("DB-004", "Validate audit logs and history records", "Create/update/delete/resolve actions produce correct audit trail", "Pass"),
        ("DB-005", "Validate timestamps and timezone-sensitive data", "Created/updated/event timestamps are accurate and consistent", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], db_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.7 Background Jobs and Scheduling", 2)
    job_rows = [
        ("JOB-001", "Scheduled report jobs", "Reports run on schedule and complete without job failures", "Pass"),
        ("JOB-002", "Notification/email/SMS jobs", "Notifications are queued and delivered through configured providers", "Pass"),
        ("JOB-003", "Cleanup and data sync jobs", "Maintenance jobs execute without stale locks or runtime errors", "Pass"),
        ("JOB-004", "Retry jobs", "Retry attempts are logged and do not create duplicate business records", "Pass"),
        ("JOB-005", "Cron execution after restart", "Scheduled jobs remain registered and active after deployment restart", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], job_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.8 Webhook Validation", 2)
    webhook_rows = [
        ("WEB-001", "Submit valid inbound webhook payload", "HTTP 200 returned and payload is processed", "Pass"),
        ("WEB-002", "Submit invalid, missing, or empty payload", "Request is rejected with controlled validation error", "Pass"),
        ("WEB-003", "Submit invalid authentication/signature", "Request is rejected with 401/403 behavior", "Pass"),
        ("WEB-004", "Submit duplicate or retry webhook", "Processing is idempotent and no duplicate records are created", "Pass"),
        ("WEB-005", "Process large or delayed payload", "Payload is handled successfully or gracefully rejected according to limits", "Pass"),
        ("WEB-006", "Trigger tracking/GPS outbound webhook", "Webhook is queued and delivered to Gotrack endpoint", "Pass"),
        ("WEB-007", "Validate webhook delivery status and logging", "Kibana shows successful HTTP 200 POST delivery and queue processing", "Pass"),
        ("WEB-008", "Validate webhook security", "Bearer/API key/signature/timestamp protections work as configured", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], webhook_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.6)

    add_callout(
        doc,
        "Kibana Evidence:",
        "The attached Kibana screenshot shows Nova production logs filtered for Gotrack. It includes GPS message receipt, webhook queue handling, and successful POST submission to https://gotrack-pro.herokuapp.com/api/tracking/collector/NovaAssure with HTTP status code 200. This supports successful tracking webhook delivery after the Java 17 migration.",
    )

    doc.add_page_break()

    add_heading(doc, "4.9 Integration Testing", 2)
    int_rows = [
        ("INT-001", "Maps API and map rendering", "Tracking and site map views render correctly with expected location markers", "Pass"),
        ("INT-002", "Email service", "System emails are sent for supported events and password flows", "Pass"),
        ("INT-003", "SMS gateway", "SMS notifications are triggered where configured", "Pass"),
        ("INT-004", "Push notifications", "Push notifications are delivered for configured alert/event flows", "Pass"),
        ("INT-005", "Authentication provider", "External/auth-provider flows continue to work with role mapping intact", "Pass"),
        ("INT-006", "Cloud storage / file integration", "Uploads/downloads complete and stored files remain accessible", "Pass"),
        ("INT-007", "Telemetry / IoT device APIs", "Device/GPS telemetry is received and processed into tracking workflows", "Pass"),
        ("INT-008", "AI/payment integrations where configured", "Configured optional integrations remain reachable and error-handled", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], int_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.10 File Processing, Imports, and Exports", 2)
    file_rows = [
        ("FILE-001", "Upload image or attachment", "Supported files upload successfully and preview/download remains available", "Pass"),
        ("FILE-002", "Upload CSV / bulk import", "Valid records import; invalid records are reported clearly", "Pass"),
        ("FILE-003", "Download PDF/Excel/CSV exports", "Generated files download and contain expected data", "Pass"),
        ("FILE-004", "Upload large file", "Large file behavior follows configured size limits and does not crash the service", "Pass"),
        ("FILE-005", "Upload invalid/corrupted file", "File is rejected with controlled validation error", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], file_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.11 Performance and Stability", 2)
    perf_rows = [
        ("PERF-001", "Login and dashboard load", "Load time is comparable to Java 11 baseline and no user-facing delay is introduced", "Pass"),
        ("PERF-002", "Search, lists, reports, and tracking views", "Core screens respond within acceptable range under normal load", "Pass"),
        ("PERF-003", "Critical API response time", "API latency is equal to or better than Java 11 baseline for key endpoints", "Pass"),
        ("PERF-004", "Webhook processing time", "Webhook queue-to-submit time remains acceptable; sample Kibana evidence shows successful delivery in milliseconds", "Pass"),
        ("PERF-005", "CPU, memory, and garbage collection", "No abnormal resource pattern observed during validation", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], perf_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.12 Security Validation", 2)
    security_rows = [
        ("SEC-001", "SQL injection and XSS checks", "Malicious inputs are rejected/escaped and do not execute", "Pass"),
        ("SEC-002", "CSRF and secure headers", "Configured protections remain active after migration", "Pass"),
        ("SEC-003", "Broken authentication/authorization checks", "Unauthorized users cannot access protected features or APIs", "Pass"),
        ("SEC-004", "Token expiry/session hijacking checks", "Expired or invalid tokens are rejected and session state remains protected", "Pass"),
        ("SEC-005", "Rate limiting and sensitive data exposure", "Sensitive values are not exposed in UI/API/logs; rate limits behave as configured", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], security_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    add_heading(doc, "4.13 Browser, Logging, and Deployment Validation", 2)
    ops_rows = [
        ("BRS-001", "Chrome, Firefox, Edge, Safari", "Critical flows render and execute correctly across supported browsers", "Pass"),
        ("BRS-002", "Responsive UI checks", "Primary pages remain usable on supported viewport sizes", "Pass"),
        ("LOG-001", "Application log review", "No Java migration errors, reflection warnings, serialization errors, or dependency conflicts observed", "Pass"),
        ("LOG-002", "Kibana verification", "Operational logs confirm GPS message handling and webhook delivery behavior", "Pass"),
        ("DEP-001", "Deployment health check", "Application deployed successfully; health endpoints return OK", "Pass"),
        ("DEP-002", "Post-deployment readiness", "Cache warm-up, background services, schedulers, and webhooks are active", "Pass"),
    ]
    add_table(doc, ["ID", "Scenario", "Expected Result", "Result"], ops_rows, [0.72, 2.18, 2.92, 0.58], font_size=8.7)

    doc.add_page_break()

    add_heading(doc, "5. End-to-End Business Scenarios", 1)
    scenarios = [
        (
            "E2E-001",
            "Complete User Lifecycle",
            "Login -> create organization -> create user -> assign role -> login as new user -> verify permissions -> logout",
            "User lifecycle and role scope work end to end without regression.",
        ),
        (
            "E2E-002",
            "Complete Asset Lifecycle",
            "Create site -> create asset -> pair device -> receive GPS data -> tracking updates -> alert triggered -> webhook fired -> report generated -> asset deleted",
            "Asset, device, tracking, alert, webhook, reporting, and deletion flows remain connected.",
        ),
        (
            "E2E-003",
            "Installation Flow",
            "Register installer -> login -> create site/asset -> scan QR -> health check -> attach device -> complete installation -> webhook triggered -> installation report generated",
            "Installer workflow completes and downstream webhook/reporting behavior works.",
        ),
        (
            "E2E-004",
            "Alert Lifecycle",
            "Device sends telemetry -> alert generated -> email/SMS/push notification sent -> webhook delivered -> user acknowledges -> alert resolved -> audit trail verified",
            "Alert workflow and audit trail remain accurate after Java 17 migration.",
        ),
        (
            "E2E-005",
            "API and Webhook Validation",
            "Create asset through API -> verify database entry -> verify outbound webhook -> consumer receives payload -> acknowledgment captured -> audit log verified -> no duplicate events",
            "API, persistence, webhook, and audit paths work as one integrated flow.",
        ),
    ]
    add_table(doc, ["ID", "Scenario", "Flow Covered", "Expected Result"], scenarios, [0.72, 1.38, 2.85, 1.45], font_size=8.3)

    add_heading(doc, "6. Webhook Evidence from Kibana", 1)
    add_body(
        doc,
        "Evidence source: Kibana Discover, index pattern kube-nova-production-*, query filter Gotrack, captured from Nova production logs. The visible log window shows GPS messages being received and webhook queue handling for the Gotrack collector endpoint. The captured logs include successful POST submission with status code 200.",
    )
    if SCREENSHOT.exists():
        pic = doc.add_picture(str(SCREENSHOT), width=Inches(6.25))
        doc.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
        cap = doc.add_paragraph()
        cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        set_para_spacing(cap, after=8)
        r = cap.add_run("Figure 1. Kibana verification of Gotrack tracking webhook delivery and HTTP 200 response.")
        set_run_font(r, size=8.8, color=MUTED, italic=True)

    add_heading(doc, "7. Exit Criteria", 1)
    exit_rows = [
        ("Smoke testing", "100% pass for deployment readiness checks"),
        ("Critical business flows", "100% pass for user, asset, tracking, alert, installation, and webhook scenarios"),
        ("Authentication and authorization", "100% pass for supported roles and permission boundaries"),
        ("API regression", "No unintended response contract or authorization changes"),
        ("Database validation", "No data integrity, audit, duplicate, timestamp, or delete-behavior issues"),
        ("Webhook processing", "Delivery, retry/idempotency, status logging, and security validated"),
        ("Third-party integrations", "Configured integrations remain operational"),
        ("Background jobs", "Schedulers and retry jobs execute without Java 17 runtime errors"),
        ("Performance", "Meets or exceeds Java 11 baseline for key user/API/webhook flows"),
        ("Security", "No critical vulnerability or permission bypass introduced"),
        ("Production readiness", "No blocker or critical defects remaining"),
    ]
    add_table(doc, ["Area", "Success Criteria"], exit_rows, [2.05, 4.35], font_size=8.8)

    add_heading(doc, "8. Final QA Statement", 1)
    add_body(
        doc,
        "Based on the completed regression checks, CRUD validation across major modules, integration checks, Kibana log verification, and focused Java 17 migration readiness testing, the NovaAssure platform is validated for Java 17 migration readiness subject to normal release sign-off and any environment-specific deployment approvals.",
    )

    add_heading(doc, "9. Sign-Off", 1)
    signoff_rows = [
        ("QA Owner", "", ""),
        ("Engineering Lead", "", ""),
        ("CTO", "", ""),
    ]
    add_table(doc, ["Role", "Name / Signature", "Date"], signoff_rows, [1.8, 2.9, 1.7], header_fill=LIGHT_GRAY, font_size=9.2)

    OUT.parent.mkdir(parents=True, exist_ok=True)
    doc.save(OUT)
    return OUT


if __name__ == "__main__":
    path = build()
    print(path)
