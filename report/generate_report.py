"""Generate the mini project report PDF for the notification dispatcher.

Run with:  python report/generate_report.py
"""

from pathlib import Path
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    HRFlowable,
    Image,
    KeepTogether,
    NextPageTemplate,
    PageBreak,
    PageTemplate,
    Paragraph,
    Spacer,
    Table,
    TableStyle,
    XPreformatted,
)
from reportlab.platypus.tableofcontents import TableOfContents

HERE = Path(__file__).resolve().parent
ASSETS = HERE / "assets"
OUTPUT = HERE / "Notification_Dispatcher_Mini_Project_Report.pdf"

TITLE = "Multi-Channel Notification Dispatcher"
SUBTITLE = "One message, every channel"
SUBJECT = "Object Oriented Programming"
INSTITUTION = "Rajalakshmi Institute of Technology"
AUTHOR = "Jagadheswar S R"
REGISTER = "2117250010038"
CLASS_NAME = "II B.E. Computer and Communication Engineering"
ACADEMIC_YEAR = "2026\u201327"
REPORT_DATE = "6 December 2026"
GITHUB_URL = "https://github.com/ifraas2007/notification-dispatcher"
ACTIONS_URL = GITHUB_URL + "/actions"

# ---------------------------------------------------------------------------
# Fonts
# ---------------------------------------------------------------------------

FONT_DIR = Path(r"C:\Windows\Fonts")


def register_font(name: str, filename: str, fallback: str) -> str:
    path = FONT_DIR / filename
    if path.exists():
        pdfmetrics.registerFont(TTFont(name, str(path)))
        return name
    return fallback


BODY = register_font("SegoeUI", "segoeui.ttf", "Helvetica")
BOLD = register_font("SegoeUI-Bold", "segoeuib.ttf", "Helvetica-Bold")
ITALIC = register_font("SegoeUI-Italic", "segoeuii.ttf", "Helvetica-Oblique")
BOLD_ITALIC = register_font("SegoeUI-BoldItalic", "segoeuiz.ttf", "Helvetica-BoldOblique")
MONO = register_font("Consolas", "consola.ttf", "Courier")
MONO_BOLD = register_font("Consolas-Bold", "consolab.ttf", "Courier-Bold")

pdfmetrics.registerFontFamily(
    "SegoeUI", normal=BODY, bold=BOLD, italic=ITALIC, boldItalic=BOLD_ITALIC
)

# ---------------------------------------------------------------------------
# Palette and geometry
# ---------------------------------------------------------------------------

INK = colors.HexColor("#0F172A")
MUTED = colors.HexColor("#64748B")
ACCENT = colors.HexColor("#4F46E5")
ACCENT_DARK = colors.HexColor("#3730A3")
ACCENT_2 = colors.HexColor("#7C3AED")
LINE = colors.HexColor("#DCE3EE")
SOFT = colors.HexColor("#F8FAFC")
CODE_BG = colors.HexColor("#F5F7FB")
WHITE = colors.white

PAGE_W, PAGE_H = A4
LEFT = 20 * mm
RIGHT = 20 * mm
TOP = 24 * mm
BOTTOM = 20 * mm
CONTENT_W = PAGE_W - LEFT - RIGHT
FRAME_H = PAGE_H - TOP - BOTTOM

# ---------------------------------------------------------------------------
# Styles
# ---------------------------------------------------------------------------

BASE = getSampleStyleSheet()


def style(name, **kwargs):
    defaults = dict(
        fontName=BODY,
        fontSize=9.8,
        leading=14,
        textColor=INK,
        alignment=TA_JUSTIFY,
        spaceAfter=5.5,
    )
    defaults.update(kwargs)
    return ParagraphStyle(name, **defaults)


S = {
    "body": style("Body"),
    "body_left": style("BodyLeft", alignment=TA_LEFT),
    "h1": style(
        "H1",
        fontName=BOLD,
        fontSize=15.5,
        leading=19,
        textColor=INK,
        alignment=TA_LEFT,
        spaceBefore=12,
        spaceAfter=6,
        keepWithNext=True,
    ),
    "h2": style(
        "H2",
        fontName=BOLD,
        fontSize=10.8,
        leading=13.5,
        textColor=ACCENT_DARK,
        alignment=TA_LEFT,
        spaceBefore=8,
        spaceAfter=3,
        keepWithNext=True,
    ),
    "bullet": style(
        "Bullet",
        leftIndent=15,
        firstLineIndent=0,
        bulletIndent=2,
        bulletFontName=BODY,
        bulletFontSize=8.5,
        spaceAfter=2.6,
    ),
    "numbered": style(
        "Numbered", leftIndent=16, firstLineIndent=-16, spaceAfter=2.6
    ),
    "caption": style(
        "Caption",
        fontName=ITALIC,
        fontSize=8.2,
        leading=10.5,
        textColor=MUTED,
        alignment=TA_CENTER,
        spaceBefore=3,
        spaceAfter=8,
    ),
    "table_header": style(
        "TableHeader",
        fontName=BOLD,
        fontSize=8.2,
        leading=10,
        textColor=WHITE,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "table_cell": style(
        "TableCell",
        fontSize=8.1,
        leading=10.2,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "table_cell_small": style(
        "TableCellSmall",
        fontSize=7.5,
        leading=9.4,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "test_cell": style(
        "TestCell",
        fontSize=7.1,
        leading=8.9,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "code": style(
        "Code",
        fontName=MONO,
        fontSize=7.2,
        leading=9.6,
        textColor=colors.HexColor("#1E293B"),
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "toc_title": style(
        "TOCTitle",
        fontName=BOLD,
        fontSize=18,
        leading=22,
        alignment=TA_LEFT,
        spaceAfter=12,
    ),
    "cover_kicker": style(
        "CoverKicker",
        fontName=BOLD,
        fontSize=10,
        leading=13,
        textColor=ACCENT,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "cover_title": style(
        "CoverTitle",
        fontName=BOLD,
        fontSize=28,
        leading=33,
        textColor=INK,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "cover_subtitle": style(
        "CoverSubtitle",
        fontName=BODY,
        fontSize=14,
        leading=18,
        textColor=ACCENT_2,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "cover_subject": style(
        "CoverSubject",
        fontName=BOLD,
        fontSize=12,
        leading=16,
        textColor=INK,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "cover_label": style(
        "CoverLabel",
        fontName=BOLD,
        fontSize=9,
        leading=13,
        textColor=MUTED,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
    "cover_value": style(
        "CoverValue",
        fontName=BODY,
        fontSize=9.5,
        leading=13,
        textColor=INK,
        alignment=TA_LEFT,
        spaceAfter=0,
    ),
}

# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------


def p(text, kind="body"):
    return Paragraph(text, S[kind])


def bullets(items):
    return [Paragraph(item, S["bullet"], bulletText="\u2022") for item in items]


def numbered(items):
    return [
        Paragraph(f"<b>{index}.</b>&nbsp;&nbsp;{item}", S["numbered"])
        for index, item in enumerate(items, 1)
    ]


def data_table(rows, widths, header=True, kind="table_cell", zebra=True):
    rendered = []
    for row_index, row in enumerate(rows):
        cell_kind = "table_header" if header and row_index == 0 else kind
        rendered.append([Paragraph(str(cell), S[cell_kind]) for cell in row])

    table = Table(
        rendered,
        colWidths=widths,
        repeatRows=1 if header else 0,
        hAlign="LEFT",
    )
    commands = [
        ("GRID", (0, 0), (-1, -1), 0.5, LINE),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 4.5),
        ("RIGHTPADDING", (0, 0), (-1, -1), 4.5),
        ("TOPPADDING", (0, 0), (-1, -1), 3.4),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 3.4),
    ]
    if header:
        commands += [
            ("BACKGROUND", (0, 0), (-1, 0), ACCENT),
            ("LINEBELOW", (0, 0), (-1, 0), 0.5, ACCENT),
        ]
    if zebra:
        start = 1 if header else 0
        for row_index in range(start, len(rendered)):
            if (row_index - start) % 2 == 1:
                commands.append(
                    ("BACKGROUND", (0, row_index), (-1, row_index), SOFT)
                )
    table.setStyle(TableStyle(commands))
    return table


def code_block(code, width=CONTENT_W):
    block = XPreformatted(escape(code.strip("\n")), S["code"])
    table = Table([[block]], colWidths=[width], hAlign="LEFT")
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, -1), CODE_BG),
                ("BOX", (0, 0), (-1, -1), 0.5, LINE),
                ("LEFTPADDING", (0, 0), (-1, -1), 7),
                ("RIGHTPADDING", (0, 0), (-1, -1), 7),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
            ]
        )
    )
    return table


def figure_row(items, height=60 * mm):
    """Place screenshots side by side at a common height, with captions."""
    columns = len(items)
    gap = 8 * mm
    column_w = (CONTENT_W - gap * (columns - 1)) / columns
    ratios = []
    for path, _ in items:
        image_w, image_h = ImageReader(str(path)).getSize()
        ratios.append(image_h / image_w)
    common_h = min(height, min(column_w * ratio for ratio in ratios))

    row = []
    widths = []
    for index, (path, caption) in enumerate(items):
        image_w, image_h = ImageReader(str(path)).getSize()
        image = Image(
            str(path),
            width=common_h * image_w / image_h,
            height=common_h,
        )
        image.hAlign = "CENTER"
        if index:
            row.append("")
            widths.append(gap)
        row.append([image, Paragraph(caption, S["caption"])])
        widths.append(column_w)

    table = Table([row], colWidths=widths, hAlign="LEFT")
    table.setStyle(
        TableStyle(
            [
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 0),
                ("RIGHTPADDING", (0, 0), (-1, -1), 0),
                ("TOPPADDING", (0, 0), (-1, -1), 0),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 0),
            ]
        )
    )
    return KeepTogether([table])


# ---------------------------------------------------------------------------
# Document template
# ---------------------------------------------------------------------------


class NumberedCanvas(canvas.Canvas):
    """Draws 'Page X of Y' once the total page count is known."""

    def __init__(self, *args, **kwargs):
        canvas.Canvas.__init__(self, *args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        total = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self._draw_page_number(total)
            canvas.Canvas.showPage(self)
        canvas.Canvas.save(self)

    def _draw_page_number(self, total):
        if self._pageNumber == 1:
            return
        self.saveState()
        self.setFont(BODY, 8)
        self.setFillColor(MUTED)
        self.drawRightString(
            PAGE_W - RIGHT, 22, f"Page {self._pageNumber} of {total}"
        )
        self.restoreState()


class ReportDoc(BaseDocTemplate):
    def __init__(self, filename, **kwargs):
        BaseDocTemplate.__init__(
            self,
            filename,
            pagesize=A4,
            leftMargin=LEFT,
            rightMargin=RIGHT,
            topMargin=TOP,
            bottomMargin=BOTTOM,
            title=TITLE + " - Mini Project Report",
            author=AUTHOR,
            subject=SUBJECT,
            **kwargs,
        )
        frame = Frame(
            LEFT, BOTTOM, CONTENT_W, FRAME_H, id="content", showBoundary=0
        )
        self.addPageTemplates(
            [
                PageTemplate(id="cover", frames=[frame], onPage=draw_cover),
                PageTemplate(id="body", frames=[frame], onPage=draw_body_page),
            ]
        )

    def afterFlowable(self, flowable):
        if not isinstance(flowable, Paragraph):
            return
        name = flowable.style.name
        if name == "H1":
            self.notify("TOCEntry", (0, flowable.getPlainText(), self.page))
        elif name == "H2":
            self.notify("TOCEntry", (1, flowable.getPlainText(), self.page))


def draw_cover(canvas_obj, doc):
    canvas_obj.saveState()
    canvas_obj.setFillColor(ACCENT)
    canvas_obj.rect(0, PAGE_H - 11 * mm, PAGE_W, 11 * mm, stroke=0, fill=1)
    canvas_obj.setFillColor(colors.HexColor("#EEF2FF"))
    canvas_obj.rect(0, 0, PAGE_W, 13 * mm, stroke=0, fill=1)
    canvas_obj.restoreState()


def draw_body_page(canvas_obj, doc):
    canvas_obj.saveState()
    canvas_obj.setFont(BODY, 7.8)
    canvas_obj.setFillColor(MUTED)
    canvas_obj.drawString(LEFT, PAGE_H - TOP + 17, TITLE)
    canvas_obj.drawRightString(PAGE_W - RIGHT, PAGE_H - TOP + 17, SUBJECT)
    canvas_obj.setStrokeColor(LINE)
    canvas_obj.setLineWidth(0.6)
    canvas_obj.line(LEFT, PAGE_H - TOP + 11, PAGE_W - RIGHT, PAGE_H - TOP + 11)
    canvas_obj.drawString(LEFT, 22, INSTITUTION)
    canvas_obj.restoreState()


# ---------------------------------------------------------------------------
# Content
# ---------------------------------------------------------------------------


def cover_page():
    story = []
    story.append(Spacer(1, 26))
    story.append(p("MINI PROJECT REPORT", "cover_kicker"))
    story.append(Spacer(1, 6))
    story.append(
        HRFlowable(
            width="100%", thickness=1.4, color=ACCENT, spaceBefore=0, spaceAfter=20
        )
    )
    story.append(p("Multi-Channel<br/>Notification Dispatcher", "cover_title"))
    story.append(Spacer(1, 10))
    story.append(p(SUBTITLE, "cover_subtitle"))
    story.append(Spacer(1, 34))
    story.append(p(SUBJECT, "cover_subject"))
    story.append(Spacer(1, 34))

    details = [
        ["Submitted by", AUTHOR],
        ["Register number", REGISTER],
        ["Class", CLASS_NAME],
        ["Institution", INSTITUTION],
        ["Academic year", ACADEMIC_YEAR],
        ["Date", REPORT_DATE],
    ]
    rows = [
        [Paragraph(label, S["cover_label"]), Paragraph(value, S["cover_value"])]
        for label, value in details
    ]
    details_table = Table(rows, colWidths=[36 * mm, 110 * mm], hAlign="LEFT")
    details_table.setStyle(
        TableStyle(
            [
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LINEBELOW", (0, 0), (-1, -2), 0.4, colors.HexColor("#E8EDF5")),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
                ("LEFTPADDING", (0, 0), (-1, -1), 0),
            ]
        )
    )
    story.append(details_table)
    story.append(Spacer(1, 48))
    story.append(
        p(
            "Department of Computer and Communication Engineering<br/>"
            "Rajalakshmi Institute of Technology<br/>"
            "Academic year 2026\u201327",
            "body_left",
        )
    )
    story.append(NextPageTemplate("body"))
    story.append(PageBreak())
    return story


def toc_page():
    story = []
    story.append(p("Table of Contents", "toc_title"))
    toc = TableOfContents(
        tableStyle=TableStyle(
            [
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 0),
                ("RIGHTPADDING", (0, 0), (-1, -1), 0),
                ("TOPPADDING", (0, 0), (-1, -1), 0),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 0),
            ]
        )
    )
    toc.dotsMinLevel = 0
    toc.levelStyles = [
        ParagraphStyle(
            "TOC0",
            fontName=BOLD,
            fontSize=9.4,
            leading=16,
            textColor=INK,
            leftIndent=0,
            rightIndent=26,
            firstLineIndent=0,
            spaceBefore=1,
        ),
        ParagraphStyle(
            "TOC1",
            fontName=BODY,
            fontSize=8.6,
            leading=12.8,
            textColor=colors.HexColor("#475569"),
            leftIndent=16,
            rightIndent=26,
            firstLineIndent=0,
            spaceBefore=0,
        ),
    ]
    story.append(toc)
    story.append(PageBreak())
    return story


def abstract():
    return [
        p("Abstract", "h1"),
        p(
            "Applications reach users over email, SMS and push, but every channel has a "
            "different provider, address format and failure mode. The <b>Multi-Channel "
            "Notification Dispatcher</b> is a Java project that hides those differences behind a single "
            "<font name='Consolas' size='8.6'>Notifier</font> contract and routes one immutable "
            "<font name='Consolas' size='8.6'>Notification</font> to any chosen subset of "
            "channels. Email, SMS and push share an "
            "<font name='Consolas' size='8.6'>AbstractNotifier</font> template that resolves the "
            "recipient, validates it and delivers, while "
            "<font name='Consolas' size='8.6'>NotificationDispatcher</font> records each attempt "
            "independently so one bad address never blocks the others. The same core is exposed "
            "through a console demo and a dependency-free browser UI built on the JDK "
            "<font name='Consolas' size='8.6'>HttpServer</font>, and is checked by 26 JUnit 5 "
            "tests on every push through GitHub Actions."
        ),
        p(
            "The project demonstrates abstraction, inheritance, polymorphism, encapsulation "
            "and composition. Delivery is simulated on the console, which leaves a clear seam "
            "for real providers without changing the dispatcher, the payload or the tests."
        ),
    ]


def introduction():
    return [
        p("1. Introduction", "h1"),
        p("1.1 Background", "h2"),
        p(
            "Almost every application needs to reach users outside the app: a welcome email, a "
            "one-time password by SMS, or a push alert. Each channel has its own provider, "
            "address format and failure behaviour. When sending code is written separately for "
            "every feature, validation is duplicated, error handling diverges, and one "
            "unreachable channel can abort a whole batch. Separating the routing rules from the "
            "transport keeps that policy in one place that can be tested without contacting a "
            "provider."
        ),
        p("1.2 Problem statement", "h2"),
        p(
            "To design and implement a notification dispatcher that accepts one immutable "
            "message, delivers it to any chosen subset of email, SMS and push, validates each "
            "address, isolates failures, reports every outcome independently, and exposes the "
            "same behaviour through a console demo and a browser interface, while demonstrating "
            "the core concepts of object-oriented programming and a reproducible CI pipeline."
        ),
        p("1.3 Objectives", "h2"),
        *bullets(
            [
                "Model email, SMS and push behind one <b>Notifier</b> contract with a shared delivery template.",
                "Keep the payload immutable, with per-channel recipients and builder validation.",
                "Route a notification to one channel, a chosen subset, or every registered channel.",
                "Isolate failures so a bad address on one channel never blocks the others.",
                "Report the outcome of every attempt with immutable result records.",
                "Provide a dependency-free web interface over the same dispatcher.",
                "Verify the behaviour with JUnit 5 and GitHub Actions, and pin the build with the Maven Wrapper.",
            ]
        ),
        p("1.4 Scope", "h2"),
        p(
            "The system covers three channels (email, SMS and push), format validation, failure "
            "isolation, a console demonstration, a browser UI served on loopback, 26 automated "
            "tests and a CI workflow on Ubuntu with Temurin JDK 26. Delivery is simulated: the "
            "notifiers print what they would send. Real provider credentials, retries and queues, "
            "message templates, persistence, authentication and delivery receipts are outside the "
            "scope of this mini project. The extension point for real delivery is the "
            "<font name='Consolas' size='8.6'>deliver</font> method of each notifier."
        ),
    ]


def requirements():
    rows = [
        ["Category", "Requirement"],
        ["Programming language", "Java 17 (source level); built and tested on JDK 26"],
        ["Build tool", "Maven 3.10.2, pinned by the included Maven Wrapper"],
        ["Testing", "JUnit 5.14.5 with Maven Surefire 3.6.1"],
        [
            "Web interface",
            "JDK built-in <font name='Consolas' size='7.2'>com.sun.net.httpserver</font>; HTML, CSS and JavaScript, no framework",
        ],
        ["Continuous integration", "GitHub Actions on ubuntu-latest, Temurin JDK 26"],
        ["Tools", "Git, GitHub, PowerShell, OpenCode AI, VS Code"],
        ["Operating system", "Windows 11 (any OS with JDK 17 or newer works)"],
        ["Hardware", "Any standard PC; a modern browser for the web UI"],
        ["Artifacts", "Executable jar plus Surefire test reports"],
    ]
    return [
        p("2. System requirements", "h1"),
        data_table(rows, [40 * mm, CONTENT_W - 40 * mm]),
    ]


def oop_design():
    concepts = [
        ["Concept", "How it is used in the project"],
        [
            "Abstraction",
            "The <b>Notifier</b> interface declares only <font name='Consolas' size='7.2'>channel()</font> and "
            "<font name='Consolas' size='7.2'>send()</font>. Callers never depend on a concrete provider.",
        ],
        [
            "Inheritance",
            "Email, SMS and push notifiers extend <b>AbstractNotifier</b>, which implements the common "
            "resolve-validate-deliver template exactly once.",
        ],
        [
            "Polymorphism",
            "The dispatcher stores <b>Notifier</b> references in an <b>EnumMap</b> and calls "
            "<font name='Consolas' size='7.2'>send()</font>; the correct channel implementation runs.",
        ],
        [
            "Encapsulation",
            "<b>Notification</b> is immutable and is created through a validating builder. The dispatcher "
            "hides its registry; results are exposed as unmodifiable records.",
        ],
        [
            "Composition",
            "A notification has many channel recipients, a result has many deliveries, and the dispatcher "
            "has many notifiers.",
        ],
        [
            "Immutability",
            "<b>Delivery</b> and <b>DispatchResult</b> are records; <b>DispatchResult</b> copies its list, and "
            "<b>Notification</b> copies its recipient map.",
        ],
        [
            "Error handling",
            "A <b>NotificationException</b> from any notifier is caught per channel and stored as a failed "
            "delivery instead of aborting the batch.",
        ],
        [
            "Collections",
            "<b>EnumMap</b>, <b>EnumSet</b>, <b>List</b>, <b>Map</b> and <b>Optional</b> model the registry, "
            "payload and outcomes with type safety.",
        ],
    ]

    hierarchy = """
Channel (enum)                  EMAIL, SMS, PUSH
Notifier (interface)            channel(); send(Notification)
└── AbstractNotifier (abstract)  final send(): resolve + validate + deliver
    ├── EmailNotifier            email format check, console delivery
    ├── SmsNotifier              phone format check, console delivery
    └── PushNotifier             device-token check, console delivery
Notification (+ Builder)        immutable subject, body, per-channel recipients
NotificationException           unchecked failure for invalid input or delivery
Delivery (record)               channel, success, error
DispatchResult (record)         list of Delivery, successes(), failures()
NotificationDispatcher          registry + routing + failure isolation
Main                            console demonstration
web.WebServer                   JDK HttpServer, page + JSON endpoints
web.WebApi                      form -> Notification -> DispatchResult -> JSON
web.WebUi                       embedded HTML, CSS and JavaScript page
"""

    classes = [
        ["Class", "Type", "Responsibility"],
        ["Channel", "Enum", "The three delivery channels: EMAIL, SMS and PUSH."],
        ["Notifier", "Interface", "The contract every channel implements: expose its channel and send a notification."],
        ["AbstractNotifier", "Abstract", "Template method that resolves the recipient, validates it and delegates to deliver()."],
        ["EmailNotifier", "Concrete", "Validates an email address and logs the simulated email with its subject and body."],
        ["SmsNotifier", "Concrete", "Validates a phone number (at least seven digits) and logs the simulated SMS."],
        ["PushNotifier", "Concrete", "Validates a device token (at least eight characters) and logs the simulated push."],
        ["Notification", "Immutable", "Holds the subject, body and per-channel recipients; built through a validating Builder."],
        ["NotificationException", "Runtime", "Signals an invalid address, a missing recipient or a delivery failure."],
        ["Delivery", "Record", "One channel outcome: channel, success flag and error text."],
        ["DispatchResult", "Record", "The list of deliveries plus helpers such as allSucceeded() and failures()."],
        ["NotificationDispatcher", "Concrete", "Registers notifiers, routes to one/several/all channels and isolates failures."],
        ["Main", "Concrete", "Runs six console scenarios from a single channel to failure isolation."],
        ["WebServer / WebApi / WebUi", "Concrete", "Serve the page, translate form input into a notification, and return JSON results."],
    ]

    return [
        p("3. Object-oriented design", "h1"),
        p("3.1 OOP concepts applied", "h2"),
        data_table(concepts, [32 * mm, CONTENT_W - 32 * mm], kind="table_cell_small"),
        p("3.2 Class hierarchy", "h2"),
        code_block(hierarchy),
        Spacer(1, 5),
        p("3.3 Class descriptions", "h2"),
        data_table(
            classes,
            [34 * mm, 24 * mm, CONTENT_W - 58 * mm],
            kind="table_cell_small",
        ),
        p("3.4 Use cases", "h2"),
        *numbered(
            [
                "Register the email, SMS and push notifiers once at start-up.",
                "Build a notification with a body and the address for each channel that should receive it.",
                "Dispatch to a single channel, a selected subset, or every registered channel.",
                "Receive an independent result for every channel, including a readable error message.",
                "Compose and send the same notification from the browser UI and see the rows update.",
            ]
        ),
        p("3.5 Flow of a dispatch", "h2"),
        *numbered(
            [
                "The dispatcher is created and each notifier is registered; duplicates fail fast.",
                "The caller builds an immutable Notification and supplies one address per channel.",
                "dispatch(), dispatchTo() or dispatchAll() selects the target channels.",
                "For each channel the dispatcher finds its notifier and calls send().",
                "AbstractNotifier resolves the recipient, validates it and calls deliver().",
                "A success or a captured failure becomes a Delivery, and DispatchResult returns the batch.",
            ]
        ),
    ]


def implementation():
    notifier_code = """
public interface Notifier {
    Channel channel();
    void send(Notification notification);
}

public abstract class AbstractNotifier implements Notifier {
    @Override
    public final void send(Notification notification) {
        String address = notification.recipientFor(channel)
                .orElseThrow(() -> new NotificationException(
                        "No " + channel + " recipient configured"));
        validate(address, notification);
        deliver(address, notification);
    }
    protected abstract void deliver(String address, Notification notification);
}
"""

    notification_code = """
public Builder to(Channel channel, String address) {
    Objects.requireNonNull(channel, "channel");
    Objects.requireNonNull(address, "address");
    if (address.isBlank()) {
        throw new IllegalArgumentException("address must not be blank");
    }
    recipients.put(channel, address);
    return this;
}

public Notification build() {
    if (body == null || body.isBlank()) {
        throw new IllegalArgumentException("body must not be blank");
    }
    if (recipients.isEmpty()) {
        throw new IllegalArgumentException("at least one recipient is required");
    }
    return new Notification(this);
}
"""

    dispatcher_code = """
public DispatchResult dispatchTo(Collection<Channel> channels,
                                 Notification notification) {
    List<Delivery> deliveries = channels.stream()
            .distinct()
            .map(channel -> {
                Notifier notifier = notifiers.get(channel);
                if (notifier == null) {
                    return Delivery.failure(channel, new NotificationException(
                            "No notifier registered for " + channel));
                }
                return send(notifier, notification);
            })
            .toList();
    return new DispatchResult(deliveries);
}

private Delivery send(Notifier notifier, Notification notification) {
    try {
        notifier.send(notification);
        return Delivery.success(notifier.channel());
    } catch (RuntimeException error) {
        return Delivery.failure(notifier.channel(), error);
    }
}
"""

    result_code = """
public record Delivery(Channel channel, boolean success, String error) {
    public static Delivery failure(Channel channel, Throwable cause) {
        String message = cause == null || cause.getMessage() == null
                ? "unknown error" : cause.getMessage();
        return new Delivery(channel, false, message);
    }
}

public record DispatchResult(List<Delivery> deliveries) {
    public DispatchResult {
        deliveries = List.copyOf(deliveries);
    }
}
"""

    api_code = """
public Response dispatch(Map<String, List<String>> form) {
    String body = value(form, "body").trim();
    List<Channel> channels = parseChannels(form.get("channels")); // loop omitted
    if (channels.isEmpty()) {
        return error(400, "Select at least one channel.");
    }
    Notification.Builder builder = Notification.builder().body(body);
    for (Channel channel : channels) {
        String address = value(form, fieldFor(channel)).trim();
        if (!address.isEmpty()) {
            builder.to(channel, address);
        }
    }
    return new Response(200, toJson(dispatcher.dispatchTo(channels, builder.build())));
}
"""

    server_code = """
public WebServer(String host, int port) throws IOException {
    this.server = HttpServer.create(new InetSocketAddress(host, port), 0);
    server.createContext("/", this::handleIndex);
    server.createContext("/api/dispatch", this::handleDispatch);
    server.createContext("/api/health", this::handleHealth);
}

// Front end: submit the form and render each channel result.
fetch('/api/dispatch', { method: 'POST', body: new URLSearchParams(new FormData(form)) })
  .then(response => response.json())
  .then(data => renderResult(data));
"""

    ci_code = """
# .github/workflows/ci.yml (excerpt)
- uses: actions/checkout@v7
- uses: actions/setup-java@v6
  with:
    distribution: temurin
    java-version: "26"
    cache: maven
- run: chmod +x mvnw
- run: ./mvnw -B -ntp verify
"""

    return [
        p("4. Implementation", "h1"),
        p("4.1 The notifier contract and template", "h2"),
        p(
            "The interface is deliberately small. The abstract base class owns the order of "
            "operations: resolve the address for its channel, validate it, then deliver. Each "
            "concrete notifier supplies only the two channel-specific steps, so the contract cannot "
            "drift between email, SMS and push."
        ),
        code_block(notifier_code),
        p("4.2 Immutable payload and builder validation", "h2"),
        p(
            "A notification is never changed after it is built. Recipients are stored in an "
            "<b>EnumMap</b> and exposed through an unmodifiable view. The builder rejects a blank "
            "body, a blank address and a notification with no recipients, so invalid payloads fail "
            "before any provider is called."
        ),
        code_block(notification_code),
        p("4.3 Routing and failure isolation", "h2"),
        p(
            "The dispatcher keeps one notifier per channel in an <b>EnumMap</b>, and duplicate "
            "registration is rejected. Each channel is sent inside its own try/catch, which is the "
            "key design decision: a <b>NotificationException</b> becomes a failed <b>Delivery</b> "
            "and the remaining channels still run."
        ),
        code_block(dispatcher_code),
        p("4.4 Immutable results", "h2"),
        p(
            "Outcomes are records rather than mutable status objects. <b>Delivery</b> carries the "
            "channel, a success flag and an error message; <b>DispatchResult</b> copies its list "
            "and offers helpers for the success and failure subsets. The console demo and the JSON "
            "API both read the same records."
        ),
        code_block(result_code),
        p("4.5 Web API", "h2"),
        p(
            "The web layer is a thin adapter. <b>WebApi</b> reads form fields, validates the channel "
            "selection, builds the same <b>Notification</b> used by the console demo, and serialises "
            "the <b>DispatchResult</b> to JSON. No routing logic is duplicated, so the browser and "
            "the console always behave identically."
        ),
        code_block(api_code),
        p("4.6 Web server and page", "h2"),
        p(
            "The server uses the JDK's built-in <b>HttpServer</b>, so the project still has no "
            "runtime dependencies. It binds to <b>127.0.0.1</b> by default and serves one embedded "
            "page plus three endpoints. The page uses <b>fetch</b> with <b>URLSearchParams</b> and "
            "renders the returned deliveries with DOM methods, so channel errors are shown as text "
            "rather than injected as HTML."
        ),
        code_block(server_code),
        p("4.7 Reproducible build and CI", "h2"),
        p(
            "The Maven Wrapper pins Maven 3.10.2, so a fresh machine downloads the same build tool. "
            "The workflow runs on every push and pull request, installs Temurin JDK 26, enables the "
            "Maven cache, prints the tool versions, runs <b>./mvnw -B -ntp verify</b> and uploads "
            "the Surefire reports and the packaged jar. The <b>mvnw</b> script is stored with LF "
            "endings through <b>.gitattributes</b> so it stays executable on Linux."
        ),
        code_block(ci_code),
    ]


def testing():
    rows = [
        ["No.", "Test case", "Input", "Expected result", "Result"],
        ["1", "Register all channels", "All three notifiers", "channels = EMAIL, SMS, PUSH", "Pass"],
        ["2", "Reject duplicate registration", "Register EMAIL twice", "IllegalStateException", "Pass"],
        ["3", "Report supported channels", "Only EMAIL registered", "EMAIL true, SMS false", "Pass"],
        ["4", "Valid email", "alice@example.com", "Delivery succeeds", "Pass"],
        ["5", "Invalid email", "not-an-email", "Invalid email address", "Pass"],
        ["6", "Valid SMS", "+1 (555) 010-2030", "Delivery succeeds", "Pass"],
        ["7", "Invalid SMS", "12345", "Invalid phone number", "Pass"],
        ["8", "Valid push", "device-token-123", "Delivery succeeds", "Pass"],
        ["9", "Invalid push", "short", "Invalid device token", "Pass"],
        ["10", "Broadcast to all", "All three recipients", "3 deliveries, all succeed", "Pass"],
        ["11", "Targeted subset", "SMS and PUSH selected", "2 deliveries", "Pass"],
        ["12", "Failure isolation", "Bad email, valid SMS/push", "1 failure, 2 successes", "Pass"],
        ["13", "Unregistered channel", "EMAIL-only dispatcher, SMS", "No notifier registered", "Pass"],
        ["14", "Missing recipient", "EMAIL dispatch, phone only", "No EMAIL recipient", "Pass"],
        ["15", "Blank body", "Body missing", "IllegalArgumentException", "Pass"],
        ["16", "No recipient", "Body only", "IllegalArgumentException", "Pass"],
        ["17", "Blank address", "to(EMAIL, \"  \")", "IllegalArgumentException", "Pass"],
        ["18", "Per-channel recipients", "One address per channel", "Addresses kept intact", "Pass"],
        ["19", "Web broadcast", "Form with three channels", "JSON succeeded = 3", "Pass"],
        ["20", "Web failure isolation", "Bad email plus valid SMS", "succeeded 1, failed 1", "Pass"],
        ["21", "Web missing recipient", "EMAIL and SMS, no email", "failed 1, missing recipient", "Pass"],
        ["22", "Web blank body", "Body = spaces", "HTTP 400, body required", "Pass"],
        ["23", "Web no channels", "Body only", "HTTP 400, select a channel", "Pass"],
        ["24", "Web no recipient", "EMAIL checked, no address", "HTTP 400, enter an address", "Pass"],
        ["25", "Web unknown channel", "channels = FAX", "HTTP 400, unknown channel", "Pass"],
        ["26", "HTTP integration", "GET / then POST /api/dispatch", "200, title, succeeded = 1", "Pass"],
    ]

    output = """
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
"""

    return [
        p("5. Testing", "h1"),
        p(
            "The suite is written with JUnit 5 and has three layers: 18 dispatcher tests organised "
            "into nested groups, 7 request-handling tests for the web API, and one integration test "
            "that starts the server on an ephemeral port and calls the real HTTP endpoints. Delivery "
            "logs are muted during tests so the report stays clean. The cases below map one-to-one "
            "to the 26 tests."
        ),
        data_table(
            rows,
            [9 * mm, 34 * mm, 45 * mm, CONTENT_W - 9 * mm - 34 * mm - 45 * mm - 12 * mm, 12 * mm],
            kind="test_cell",
        ),
        Spacer(1, 5),
        p("Local Maven run (the same command runs in CI):", "body_left"),
        code_block(output),
    ]


def results():
    success_table = [
        ["Channel", "Recipient", "Simulated transport", "Result"],
        ["EMAIL", "alice@example.com", "SMTP log with subject and body", "OK"],
        ["SMS", "+1 (555) 010-2030", "SMS gateway log", "OK"],
        ["PUSH", "device-token-abc123", "Push provider log", "OK"],
    ]
    failure_table = [
        ["Channel", "Recipient", "Detail", "Result"],
        ["EMAIL", "not-an-email", "Invalid email address: not-an-email", "Failed"],
        ["SMS", "+1 (555) 010-2030", "Delivered", "OK"],
        ["PUSH", "device-token-abc123", "Delivered", "OK"],
    ]
    console = """
== 2. Broadcast to every channel ==
[EMAIL] -> alice@example.com | subject="Welcome aboard" body="Thanks for signing up!"
[SMS  ] -> +1 (555) 010-2030 | body="Thanks for signing up!"
[PUSH ] -> device-token-abc123 | body="Thanks for signing up!"
  [OK]   EMAIL
  [OK]   SMS
  [OK]   PUSH

== 4. Failure isolation (one bad address) ==
  [FAIL] EMAIL Invalid email address: not-an-email
  [OK]   SMS
  [OK]   PUSH
Succeeded 2/3, failed 1
"""

    verification = [
        ["Check", "Result"],
        ["Local Maven build (verify)", "26 tests, 0 failures; jar packaged (37,809 bytes)"],
        ["GitHub Actions run 47638244512", "Success on Temurin JDK 26 / Maven 3.10.2"],
        ["Artifacts", "notification-dispatcher-jar and surefire-reports"],
        ["Console demo", "Exit code 0; six scenarios printed"],
        ["Web UI and API", "Health check, broadcast and failure isolation verified"],
    ]

    return [
        p("6. Results", "h1"),
        p("6.1 Worked example", "h2"),
        p(
            "Alice sends one notification to all three channels. The dispatcher routes the same "
            "message three times, and each notifier resolves its own recipient. The table shows the "
            "per-channel outcome and the console excerpt shows the actual simulated delivery."
        ),
        data_table(
            success_table,
            [20 * mm, 42 * mm, CONTENT_W - 20 * mm - 42 * mm - 17 * mm, 17 * mm],
        ),
        Spacer(1, 5),
        code_block(console),
        p(
            "The second run uses an invalid email address. Email fails during validation, but SMS "
            "and push are still attempted because each channel is isolated inside the dispatcher. "
            "The summary reports two successes out of three."
        ),
        KeepTogether(
            data_table(
                failure_table,
                [20 * mm, 42 * mm, CONTENT_W - 20 * mm - 42 * mm - 17 * mm, 17 * mm],
            )
        ),
        p("6.2 Output screenshots", "h2"),
        p(
            "The browser interface is served by the same dispatcher. The first screenshot shows the "
            "successful broadcast; the second shows the failure-isolation case, where the email row "
            "turns red and the other two channels remain green."
        ),
        figure_row(
            [
                (
                    ASSETS / "ui-success.jpeg",
                    "Figure 1: Successful broadcast to email, SMS and push (3/3).",
                ),
                (
                    ASSETS / "ui-failure.jpeg",
                    "Figure 2: Failure isolation: invalid email fails, SMS and push succeed (2/3).",
                ),
            ]
        ),
        p("6.3 Verification summary", "h2"),
        data_table(verification, [56 * mm, CONTENT_W - 56 * mm]),
        Spacer(1, 4),
        p(
            f"The workflow is available at <link href=\"{ACTIONS_URL}\" color=\"#4F46E5\">{ACTIONS_URL}</link>. "
            "Each run prints the Java and Maven versions, executes all 26 tests, packages the jar "
            "and uploads both the jar and the Surefire reports."
        ),
    ]


def closing():
    return [
        p("7. Limitations", "h1"),
        *bullets(
            [
                "Delivery is simulated by printing to the console; no real email, SMS or push is sent.",
                "No provider credentials, retries, rate limiting, queues or delivery receipts are implemented.",
                "Address checks are format-only; they cannot prove that a mailbox or phone number exists.",
                "The web UI binds to loopback by default and has no authentication or HTTPS.",
                "Notifications, results and history are kept in memory only; nothing is persisted.",
            ]
        ),
        p("8. Future scope", "h1"),
        *bullets(
            [
                "Add real transports: Jakarta Mail or an email API, Twilio or AWS SNS for SMS, and FCM/APNs for push, with secrets supplied through environment variables.",
                "Introduce retries with exponential backoff, a dead-letter queue and asynchronous dispatch.",
                "Add message templates, attachments, scheduling and per-user preferences.",
                "Persist delivery history and expose metrics, dashboards and delivery receipts.",
                "Secure the web UI with authentication, HTTPS, CSRF protection and configurable CORS.",
                "Add more channels (WhatsApp, webhook, Slack) through the same Notifier contract and support provider failover.",
            ]
        ),
        p("9. Conclusion", "h1"),
        p(
            "The project meets its goal of routing one notification across several channels through a "
            "single, testable contract. The <b>Notifier</b> interface and <b>AbstractNotifier</b> "
            "template keep the channel-specific code small, the dispatcher isolates failures so one "
            "bad address cannot block the others, and the immutable records make every outcome "
            "explicit. The same core serves the console demo and the browser UI, while Maven, JUnit 5 "
            "and GitHub Actions provide a reproducible build. Working on this project strengthened my "
            "understanding of abstraction, inheritance, polymorphism, encapsulation and composition, "
            "and of separating business rules from transport and presentation. The design leaves a "
            "clear seam for real providers, so the simulated notifiers can be replaced without "
            "changing the dispatcher, the payload or the tests."
        ),
    ]


def references():
    items = [
        "Herbert Schildt, <i>Java: The Complete Reference</i>, 12th edition, McGraw-Hill, 2021.",
        "Oracle, <i>Java SE 17 API Specification</i>, docs.oracle.com/en/java/javase/17/docs/api/.",
        "JUnit Team, <i>JUnit 5 User Guide</i>, junit.org/junit5/docs/current/user-guide/.",
        "Apache Maven, <i>Maven Wrapper</i>, maven.apache.org/tools/wrapper/.",
        "GitHub, <i>GitHub Actions Documentation</i>, docs.github.com/actions.",
        "Oracle, <i>com.sun.net.httpserver</i>, docs.oracle.com/en/java/javase/17/docs/api/jdk.httpserver/.",
        "Mozilla, <i>Fetch API</i> and <i>URLSearchParams</i>, developer.mozilla.org.",
        "Apache Maven, <i>Maven Surefire Plugin</i>, maven.apache.org/surefire/.",
    ]
    return [p("References", "h1"), *numbered(items)]


def appendix():
    return [
        p("Appendix: project links", "h1"),
        *bullets(
            [
                f"GitHub repository: <link href=\"{GITHUB_URL}\" color=\"#4F46E5\">{GITHUB_URL}</link>",
                f"CI runs: <link href=\"{ACTIONS_URL}\" color=\"#4F46E5\">{ACTIONS_URL}</link>",
                "Web UI: http://127.0.0.1:8080 (start with <b>.\\run-web.ps1</b> or the Maven command in the README).",
                "Core source: <b>src/main/java/com/example/notify</b>",
                "Web source: <b>src/main/java/com/example/notify/web</b>",
                "Tests: <b>src/test/java/com/example/notify</b>",
            ]
        ),
    ]


# ---------------------------------------------------------------------------
# Build
# ---------------------------------------------------------------------------


def build():
    story = []
    story += cover_page()
    story += toc_page()
    story += abstract()
    story += introduction()
    story += requirements()
    story += oop_design()
    story += implementation()
    story += testing()
    story += results()
    story += closing()
    story += references()
    story += appendix()

    doc = ReportDoc(str(OUTPUT))
    doc.multiBuild(story, canvasmaker=NumberedCanvas)
    print(f"Wrote {OUTPUT}")


if __name__ == "__main__":
    build()
