// Builds the sidebar + topbar so we don't repeat the same HTML on every page.
function renderLayout(activePage) {
    const menuItems = [
        { key: "dashboard", label: "Dashboard", href: "/pages/dashboard.html" },
        { key: "employees", label: "Employees", href: "/pages/employees.html" },
        { key: "departments", label: "Departments", href: "/pages/departments.html" },
        { key: "attendance", label: "Attendance", href: "/pages/attendance.html" },
        { key: "leaves", label: "Leave Requests", href: "/pages/leaves.html" },
        { key: "payroll", label: "Payroll", href: "/pages/payroll.html" }
    ];

    const navHtml = menuItems.map(item =>
        `<a href="${item.href}" class="${item.key === activePage ? 'active' : ''}">${item.label}</a>`
    ).join("");

    document.getElementById("sidebar").innerHTML = `
        <h2>Payroll System</h2>
        <nav>${navHtml}</nav>
    `;

    document.getElementById("userBadge").innerHTML = `
        ${getEmail()} (${getRole()})
        <button class="btn-secondary" onclick="logout()" style="margin-left: 10px;">Logout</button>
    `;
}
