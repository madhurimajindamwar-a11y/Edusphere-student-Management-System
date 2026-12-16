// ================================
// EDUSPHERE STUDENT PORTAL
// ================================

const API = "./api";

let token = sessionStorage.getItem("token");
let allCourses = [];

const get = id => document.getElementById(id);

// ================================
// LOGIN AND REGISTER SWITCH
// ================================

get("showRegister").onclick = () => {
    get("loginBox").classList.add("hidden");
    get("registerBox").classList.remove("hidden");
};

get("showLogin").onclick = () => {
    get("registerBox").classList.add("hidden");
    get("loginBox").classList.remove("hidden");
};

// ================================
// SHOW AND HIDE PASSWORD
// ================================

get("togglePassword").onclick = () => {

    const password = get("loginPassword");

    const show = password.type === "password";

    password.type = show ? "text" : "password";

    get("togglePassword").innerHTML = show
        ? '<i class="fa-regular fa-eye-slash"></i>'
        : '<i class="fa-regular fa-eye"></i>';

    get("togglePassword").setAttribute(
        "aria-label",
        show ? "Hide password" : "Show password"
    );
};

// ================================
// STUDENT REGISTRATION
// ================================

get("registerForm").addEventListener("submit", async e => {

    e.preventDefault();

    const student = {
        name: get("regName").value.trim(),
        rollNumber: get("regRoll").value.trim(),
        email: get("regEmail").value.trim(),
        password: get("regPassword").value,
        branchCode: get("regBranch").value,
        regulation: get("regPlan").value,
        semester: Number(get("regSemester").value)
    };

    const message = get("registerMessage");
    const button = e.submitter;

    button.disabled = true;
    message.textContent = "";

    try {

        const response = await fetch(API + "/auth/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(student)
        });

        if (response.ok) {

            get("registerForm").reset();

            get("loginEmail").value = student.email;

            get("showLogin").click();

            get("loginMessage").style.color = "#10b981";

            get("loginMessage").textContent =
                "Registration successful! Please sign in.";

        } else if (response.status === 409) {

            message.textContent =
                "Email or roll number already registered.";

        } else {

            message.textContent =
                "Registration failed. Check your details.";

        }

    } catch (error) {

        message.textContent =
            "Unable to connect to the server.";

    } finally {

        button.disabled = false;
    }
});

// ================================
// STUDENT LOGIN
// ================================

get("loginForm").addEventListener("submit", async e => {

    e.preventDefault();

    const loginData = {
        email: get("loginEmail").value.trim(),
        password: get("loginPassword").value
    };

    const message = get("loginMessage");
    const button = e.submitter;

    message.style.color = "#dc2626";
    message.textContent = "";
    button.disabled = true;

    try {

        const response = await fetch(API + "/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(loginData)
        });

        if (!response.ok) {

            message.textContent = "Invalid email or password.";

            return;
        }

        const data = await response.json();

        if (!data.token) {
            throw new Error("Token missing");
        }

        token = data.token;

        sessionStorage.setItem("token", token);

        get("loginForm").reset();

        await loadDashboard();

    } catch (error) {

        message.textContent =
            "Unable to connect to the server.";

    } finally {

        button.disabled = false;
    }
});

// ================================
// AUTHENTICATED API REQUEST
// ================================

async function fetchData(endpoint) {

    const response = await fetch(API + endpoint, {

        headers: {
            "Authorization": "Bearer " + token
        }

    });

    if (response.status === 401) {

        logout();

        throw new Error("Session expired");
    }

    if (!response.ok) {

        throw new Error("Unable to load data");
    }

    return response.json();
}

// ================================
// LOAD DASHBOARD
// ================================

async function loadDashboard() {

    try {

        const [student, courses] = await Promise.all([
            fetchData("/students/profile"),
            fetchData("/courses")
        ]);

        allCourses = courses;

        get("authPage").classList.add("hidden");
        get("dashboard").classList.remove("hidden");

        get("studentName").textContent = student.name;

        get("studentRoll").textContent =
            student.rollNumber;

        get("welcomeName").textContent =
            "Welcome back, " +
            student.name.split(" ")[0] + "!";

        get("avatar").textContent = student.name
            .split(/\s+/)
            .map(word => word[0])
            .join("")
            .substring(0, 2)
            .toUpperCase();

        get("semester").textContent = student.semester;

        get("branchCode").textContent =
            student.branch.branchCode;

        get("totalCourses").textContent = courses.length;

        get("courseSearch").value = "";
        get("planSelect").value = student.regulation || "AUTO";
        const au = student.effectiveRegulation === "R24";
        const incomplete = courses.some(c => c.credits == null);
        const total = creditTotal(courses);
        const groups = courses.filter(c => c.options?.length).length;
        get("totalCredits").textContent = total ?? "—";
        get("planSummary").textContent = [
            au ? "AU R24" : "Existing courses", student.branch.branchCode,
            "Semester " + student.semester, total == null ? "Credits pending" : total + " credits",
            groups ? groups + (groups === 1 ? " choice group" : " choice groups") : ""
        ].filter(Boolean).join("  ·  ");
        get("planNote").textContent = !au ? "If your syllabus follows R24, choose AU R24." :
            !courses.length ? "No verified R24 list for this semester yet. You can still view existing courses." :
            incomplete ? "Exam subjects only. Labs, course codes and credit totals await the full syllabus." :
            groups ? "Choose one subject per group. Each group counts once toward your total." :
            "Credits include practical and project work.";

        get("currentDate").textContent =
            new Date().toLocaleDateString("en-IN", {
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"
            });

        displayCourses(courses);
        displayProfile(student);

    } catch (error) {

        get("loginMessage").textContent =
            "Unable to load dashboard. Please sign in again.";

    }
}

// ================================
// DISPLAY COURSE CARDS
// ================================

function creditTotal(rows) {
    return !rows.length || rows.some(c => c.credits == null) ? null :
        rows.reduce((sum,c) => sum + c.credits, 0);
}

get("planSelect").addEventListener("change", async event => {
    const select = event.target;
    select.disabled = true;
    try {
        const res = await fetch(API + "/students/regulation?value=" + encodeURIComponent(select.value), {
            method: "PUT", headers: {Authorization: "Bearer " + token}
        });
        if (res.status === 401) return logout();
        if (!res.ok) throw Error();
        await loadDashboard();
    } catch {
        get("planNote").textContent = "Could not save. Refresh and try again.";
    } finally { select.disabled = false; }
});

function displayCourses(courses) {

    const container = get("courseContainer");

    container.replaceChildren();

    if (courses.length === 0) {

        container.textContent = "No courses found.";

        return;
    }

    courses.forEach(course => {

        const card = document.createElement("div");

        card.className = "course-card";
        card.dataset.courseId = String(course.id);
        card.tabIndex = 0;
        card.setAttribute("role", "button");
        card.onkeydown = e => {
            if (e.key === "Enter" || e.key === " ") { e.preventDefault(); card.click(); }
        };

        card.innerHTML = `
            <div class="course-top">

                <div class="course-icon" aria-hidden="true">${String(allCourses.indexOf(course)+1).padStart(2, "0")}</div>

                <span class="course-code"></span>

            </div>

            <h3></h3>

            <p></p>

            <div class="course-footer">

                <span>
                    <i class="fa-solid fa-layer-group"></i>
                    <span class="course-semester"></span>
                </span>

                <span>
                    <i class="fa-solid fa-award"></i>
                    <span class="course-credits"></span>
                </span>

            </div>
        `;

        card.querySelector(".course-code").textContent =
            course.courseCode || "Code pending";

        card.querySelector("h3").textContent =
            course.courseName;

        card.querySelector("p").textContent =
            course.options?.length ? course.description + " · View options" :
                course.description === "AU R24" ? "Semester course" : course.description;
        if (course.options?.length) card.classList.add("choice-card");

        card.querySelector(".course-semester").textContent =
            "Semester " + course.semester;

        card.querySelector(".course-credits").textContent =
            course.credits == null ? "Credits pending" : course.credits + (course.credits === 1 ? " credit" : " credits");

        container.appendChild(card);

    });
}

// ================================
// STUDENT PROFILE
// ================================

function displayProfile(student) {

    const profile = get("profileDetails");

    profile.replaceChildren();

    const details = {

        "Full Name": student.name,
        "Roll Number": student.rollNumber,
        "Email Address": student.email,
        "Branch": student.branch.branchName,
        "Branch Code": student.branch.branchCode,
        "Semester": student.semester,
        "Role": student.role

    };

    Object.entries(details).forEach(([key, value]) => {

        const row = document.createElement("div");

        row.className = "profile-row";

        const label = document.createElement("span");

        label.textContent = key;

        const information = document.createElement("strong");

        information.textContent = value;

        row.append(label, information);

        profile.appendChild(row);

    });
}

// ================================
// COURSE SEARCH
// ================================

get("courseSearch").addEventListener("input", e => {

    const search = e.target.value.toLowerCase().trim();

    const filteredCourses = allCourses.filter(course =>

        course.courseName.toLowerCase().includes(search) ||

        (course.courseCode || "").toLowerCase().includes(search) ||
        course.options?.some(o => o.toLowerCase().includes(search))
    );

    displayCourses(filteredCourses);
});

// ================================
// SIDEBAR NAVIGATION
// ================================

document.querySelectorAll(".nav-item").forEach(button => {

    button.addEventListener("click", () => {

        document.querySelectorAll(".nav-item")
            .forEach(item => item.classList.remove("active"));

        button.classList.add("active");

        const page = button.dataset.page;

        get("overviewSection").classList.add("hidden");
        get("coursesSection").classList.add("hidden");
        get("profileSection").classList.add("hidden");

        if (page === "overview") {

            get("pageTitle").textContent = "Dashboard";

            get("overviewSection").classList.remove("hidden");
            get("coursesSection").classList.remove("hidden");

        }

        if (page === "courses") {

            get("pageTitle").textContent = "My Courses";

            get("coursesSection").classList.remove("hidden");

        }

        if (page === "profile") {

            get("pageTitle").textContent = "My Profile";

            get("profileSection").classList.remove("hidden");

        }

    });
});

// ================================
// LOGOUT
// ================================

function logout() {

    sessionStorage.removeItem("token");

    token = null;

    window.location.reload();
}

get("logoutBtn").addEventListener("click", logout);

// ================================
// RESTORE LOGIN AFTER REFRESH
// ================================

if (token) {
    loadDashboard();
}
// CLICKABLE DASHBOARD CARDS

const statCards = document.querySelectorAll(".stat-card");

statCards.forEach(card => {
    card.style.cursor = "pointer";
});

// Total Courses
statCards[0].onclick = () => {
    document.querySelector('[data-page="courses"]').click();
};

// Current Semester
statCards[1].onclick = () => {
    document.querySelector('[data-page="courses"]').click();
};

// Total Credits
statCards[2].onclick = () => {
    showCredits();
};

// Branch
statCards[3].onclick = () => {
    document.querySelector('[data-page="profile"]').click();
};

// COURSE DETAILS AND CREDITS POPUP

const popup = document.createElement("dialog");

popup.className = "details-popup";

document.body.appendChild(popup);

function openPopup(title) {

    popup.replaceChildren();

    const close = document.createElement("button");

    close.className = "close-popup";
    close.textContent = "×";
    close.setAttribute("aria-label", "Close");

    close.onclick = () => popup.close();

    const heading = document.createElement("h2");

    heading.textContent = title;

    popup.append(close, heading);

    popup.showModal();
}

function addDetail(label, value) {

    const row = document.createElement("div");

    row.className = "detail-row";

    const name = document.createElement("span");

    name.textContent = label;

    const info = document.createElement("strong");

    info.textContent = value;

    row.append(name, info);

    popup.appendChild(row);
}

// DISPLAY CREDIT BREAKDOWN

function showCredits() {

    openPopup("Credit Breakdown");

    allCourses.forEach(c => addDetail(c.courseName, c.credits ?? "Pending"));
    addDetail("Total Credits", creditTotal(allCourses) ?? "Pending");
}

// OPEN INDIVIDUAL COURSE
function openCourse(course) {

    openPopup(course.courseName);

    addDetail(course.options?.length ? "Group" : "Course Code", course.courseCode || "Pending");
    addDetail("Semester", course.semester);
    addDetail("Credits", course.credits ?? "Pending");
    addDetail("Branch", course.branch.branchCode);

    if (course.options?.length) {
        const title = document.createElement("h3");
        title.textContent = "Choose one subject";
        const list = document.createElement("ul");
        list.className = "choice-list";
        for (const option of course.options) {
            const li = document.createElement("li");
            li.textContent = option;
            list.appendChild(li);
        }
        popup.append(title, list);
        return;
    }
    const units = course.id < 0 ? null : syllabus[course.courseCode];

    if (!units) {

        const message = document.createElement("p");

        message.textContent = "Syllabus will be available soon.";

        popup.appendChild(message);

        return;
    }

    const heading = document.createElement("h3");

    heading.textContent = "Course Syllabus";

    heading.className = "syllabus-title";

    popup.appendChild(heading);

    const progressText = document.createElement("div");

    progressText.className = "progress-text";

    const progressBar = document.createElement("div");

    progressBar.className = "progress-bar";

    const progressFill = document.createElement("div");

    progressFill.className = "progress-fill";

    progressBar.appendChild(progressFill);

    popup.append(progressText, progressBar);

    const studentId = get("studentRoll").textContent;

    const key = "progress_" + studentId +
                "_" + course.courseCode;

    let completed = JSON.parse(
        localStorage.getItem(key) || "[]"
    );

    function updateProgress() {

        const percentage = Math.round(
            completed.length / units.length * 100
        );

        progressText.textContent =
            "Course Progress: " + percentage + "%";

        progressFill.style.width = percentage + "%";

        localStorage.setItem(
            key,
            JSON.stringify(completed)
        );
    }

    units.forEach((unit, index) => {

        const row = document.createElement("label");

        row.className = "unit-row";

        const checkbox = document.createElement("input");

        checkbox.type = "checkbox";

        checkbox.checked = completed.includes(index);

        const title = document.createElement("span");

        title.textContent =
            "Unit " + (index + 1) + " – " + unit;

        checkbox.onchange = () => {

            if (checkbox.checked) {

                completed.push(index);

            } else {

                completed = completed.filter(
                    item => item !== index
                );
            }

            updateProgress();
        };

        row.append(checkbox, title);

        popup.appendChild(row);

    });

    updateProgress();
}

// HANDLE COURSE CARD CLICKS

get("courseContainer").addEventListener("click", event => {

    const card = event.target.closest(".course-card");

    if (!card) return;

    const course = allCourses.find(item => String(item.id) === card.dataset.courseId);

    if (course) {
        openCourse(course);
    }
});
// COURSE SYLLABUS

const syllabus = {

    ECE501: [
        "Discrete Time Signals and Systems",
        "Discrete Fourier Transform",
        "Fast Fourier Transform",
        "IIR Filter Design",
        "FIR Filter Design"
    ],

    ECE502: [
        "Introduction to VLSI Technology",
        "MOS Transistor Characteristics",
        "CMOS Logic Design",
        "Sequential Circuit Design",
        "Physical Design and Verification"
    ],

    ECE503: [
        "Introduction to Digital Communication",
        "Pulse Code Modulation",
        "Digital Modulation Techniques",
        "Information Theory",
        "Error Control Coding"
    ],

    ECE504: [
        "8086 Microprocessor Architecture",
        "Assembly Language Programming",
        "Peripheral Interfacing",
        "8051 Microcontroller",
        "Timers and Interrupts"
    ],

    ECE505: [
        "Vector Analysis",
        "Electrostatic Fields",
        "Magnetostatic Fields",
        "Maxwell's Equations",
        "Electromagnetic Wave Propagation"
    ],

    ECE506: [
        "Verilog HDL Fundamentals",
        "Combinational Circuit Design",
        "Sequential Circuit Design",
        "CMOS Inverter Simulation",
        "Synthesis and Timing Analysis"
    ]
};