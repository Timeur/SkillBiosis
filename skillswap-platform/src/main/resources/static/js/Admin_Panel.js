// =======================
// Admin_Panel.js (FINAL FIXED)
// =======================

console.log("Admin_Panel JS loaded");

/* ---------------- HELPERS ---------------- */
function escapeHtml(s) {
  if (s === null || s === undefined) return '';
  return String(s)
    .replaceAll('&','&amp;')
    .replaceAll('<','&lt;')
    .replaceAll('>','&gt;')
    .replaceAll('"','&quot;');
}

/* ---------- CUSTOM ALERT ---------- */
function showAlert(message, type = 'error') {
  const alertBox = document.getElementById('customAlert');
  const alertMessage = document.getElementById('alertMessage');
  const alertIcon = alertBox.querySelector('.alert-icon');

  alertMessage.textContent = message;

  if (type === 'success') {
    alertIcon.textContent = '✅';
    alertBox.classList.add('alert-success');
    alertBox.classList.remove('alert-error');
  } else {
    alertIcon.textContent = '⚠️';
    alertBox.classList.add('alert-error');
    alertBox.classList.remove('alert-success');
  }

  alertBox.classList.add('show');
}

// Закрытие ТОЛЬКО по кнопке OK
document.getElementById('alertButton')?.addEventListener('click', () => {
  const alertBox = document.getElementById('customAlert');
  alertBox.classList.remove('show');
});



/* ---------------- STATE ---------------- */
let CURRENT_ADMIN_ID = null;
let CURRENT_ADMIN_EMAIL = null;
let allUsers = [];
let allCategories = [];

/* ---------------- DOM ELEMENTS ---------------- */
const navButtons = document.querySelectorAll('.nav-btn');
const sections = document.querySelectorAll('.admin-section');
const searchInput = document.querySelector('.search-input');

const usersTbody = document.getElementById('usersTableBody');
const usersCountEl = document.getElementById('usersCount');

const categoriesGrid = document.getElementById('categoriesGrid');

const editUserModal = document.getElementById('editUserModal');
const editUserForm = document.getElementById('editUserForm');

const categoryModal = document.getElementById('categoryModal');
const categoryForm = document.getElementById('categoryForm');

/* ---------------- LOAD CURRENT ADMIN ---------------- */
async function loadCurrentAdmin() {
  try {
    const res = await fetch('/api/auth/me');
    if (!res.ok) return;

    const data = await res.json();
    CURRENT_ADMIN_ID = data.id;
    CURRENT_ADMIN_EMAIL = data.email;

    window.CURRENT_ADMIN_ID = CURRENT_ADMIN_ID;
    window.CURRENT_ADMIN_EMAIL = CURRENT_ADMIN_EMAIL;

  } catch (err) {
    console.warn("loadCurrentAdmin error", err);
  }
}

/* ---------------- NAVIGATION ---------------- */
function activateSection(sectionName) {
  navButtons.forEach(btn =>
    btn.classList.toggle("active", btn.dataset.section === sectionName)
  );

  sections.forEach(sec =>
    sec.classList.toggle("active", sec.id === sectionName + "-section")
  );

  if (searchInput) {
    searchInput.placeholder = sectionName === "users"
      ? "Search users..."
      : "Search categories...";
    searchInput.value = "";
  }

  applySearch();
}

navButtons.forEach(btn =>
  btn.addEventListener("click", () => activateSection(btn.dataset.section))
);

/* ---------------- USERS ---------------- */
async function fetchUsers() {
  try {
    const res = await fetch("/api/admin/users");
    if (!res.ok) throw new Error("HTTP " + res.status);

    allUsers = await res.json();
    renderUsers(allUsers);
  } catch (err) {
    console.error("fetchUsers error", err);
    showAlert("Failed to load users");
    renderUsers([]);
  }
}

function renderUsers(list) {
  usersTbody.innerHTML = "";
  usersCountEl.textContent = list.length;

  list.forEach(u => {
    const tr = document.createElement("tr");

    const fullName = ((u.first_name || "") + " " + (u.last_name || "")).trim() || "-";
    const status = u.active ? "Active" : "Blocked";

    tr.innerHTML = `
      <td>${escapeHtml(u.id)}</td>
      <td>${escapeHtml(u.email)}</td>
      <td>${escapeHtml(fullName)}</td>
      <td>${escapeHtml(u.role)}</td>
      <td>${escapeHtml(status)}</td>
      <td class="actions-cell"></td>
    `;

    const actions = tr.querySelector(".actions-cell");

    const isSelf =
      Number(u.id) === Number(CURRENT_ADMIN_ID) ||
      (u.email || "").toLowerCase() === (CURRENT_ADMIN_EMAIL || "").toLowerCase();

    if (!isSelf) {
      const editBtn = document.createElement("button");
      editBtn.className = "btn btn-small btn-primary btn-edit-user";
      editBtn.textContent = "Edit";
      editBtn.dataset.userid = u.id;

      const delBtn = document.createElement("button");
      delBtn.className = "btn btn-small btn-danger btn-delete-user";
      delBtn.textContent = "Delete";
      delBtn.dataset.userid = u.id;

      actions.append(editBtn, delBtn);
    } else {
      actions.innerHTML = `<span style="color:#888">(your account)</span>`;
    }

    usersTbody.appendChild(tr);
  });
}

/* delegated user clicks */
usersTbody.addEventListener("click", e => {
  const editBtn = e.target.closest(".btn-edit-user");
  if (editBtn) {
    const id = Number(editBtn.dataset.userid);
    const user = allUsers.find(u => Number(u.id) === id);
    if (!user) return showAlert("User not found");

    openEditUserModal(user);
    return;
  }

  const delBtn = e.target.closest(".btn-delete-user");
  if (delBtn) {
    const id = Number(delBtn.dataset.userid);
    if (confirm("Delete this user?")) deleteUser(id);
  }
});

/* edit user modal */
let editingUserId = null;

function openEditUserModal(user) {
  editingUserId = user.id;
  document.getElementById("userEmail").value = user.email;
  document.getElementById("userRole").value = user.role;
  document.getElementById("userStatus").value = user.active ? "true" : "false";

  editUserModal.classList.add("show");
}

function closeEditUserModal() {
  editingUserId = null;
  editUserModal.classList.remove("show");
}

window.closeEditUserModal = closeEditUserModal;

editUserForm.addEventListener("submit", async e => {
  e.preventDefault();
  if (!editingUserId) return;

  try {
    const payload = {
      role: document.getElementById("userRole").value,
      active: document.getElementById("userStatus").value === "true"
    };

    const res = await fetch(`/api/admin/users/${editingUserId}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (!res.ok) throw new Error(await res.text());

    showAlert("User updated");
    await fetchUsers();
    closeEditUserModal();
  } catch (err) {
    console.error(err);
    showAlert("Update failed: " + err.message);
  }
});

/* delete user */
async function deleteUser(id) {
  try {
    const res = await fetch(`/api/admin/users/${id}`, { method: "DELETE" });
    if (!res.ok) throw new Error(await res.text());

    showAlert("User deleted");
    await fetchUsers();
  } catch (err) {
    console.error(err);
    showAlert("Delete failed: " + err.message);
  }
}

/* ---------------- CATEGORIES ---------------- */
async function fetchCategories() {
  try {
    const res = await fetch("/api/admin/categories");
    if (!res.ok) throw new Error("HTTP " + res.status);

    allCategories = await res.json();
    renderCategories(allCategories);
  } catch (err) {
    console.error("fetchCategories error", err);
    showAlert("Failed to load categories");
    renderCategories([]);
  }
}

function renderCategories(list) {
  categoriesGrid.innerHTML = "";

  list.forEach(cat => {
    const card = document.createElement("div");
    card.className = "category-card";

    const isOther = (cat.name || "").toLowerCase() === "other";

    card.innerHTML = `
      <div class="category-color" style="background:${escapeHtml(cat.color)};"></div>
      <div class="category-name">${escapeHtml(cat.name)}</div>
      <div class="category-actions"></div>
    `;

    const actions = card.querySelector(".category-actions");

    if (!isOther) {
      const editBtn = document.createElement("button");
      editBtn.className = "btn btn-small btn-primary btn-edit-cat";
      editBtn.textContent = "Edit";
      editBtn.dataset.catid = cat.id;

      const delBtn = document.createElement("button");
      delBtn.className = "btn btn-small btn-danger btn-delete-cat";
      delBtn.textContent = "Delete";
      delBtn.dataset.catid = cat.id;

      actions.append(editBtn, delBtn);
    } else {
      actions.innerHTML = `<span style="color:#888">(system)</span>`;
    }

    categoriesGrid.appendChild(card);
  });
}

/* category delegated clicks */
categoriesGrid.addEventListener("click", e => {
  const editBtn = e.target.closest(".btn-edit-cat");
  if (editBtn) {
    const id = Number(editBtn.dataset.catid);
    const cat = allCategories.find(c => Number(c.id) === id);
    if (!cat) return showAlert("Category not found");

    showEditCategoryModal(cat);
    return;
  }

  const delBtn = e.target.closest(".btn-delete-cat");
  if (delBtn) {
    const id = Number(delBtn.dataset.catid);

    if (confirm('Delete category? Skills will be moved to "Other".')) {
      deleteCategory(id);
    }
  }
});

/* category modals */
let editingCategoryId = null;

function showAddCategoryModal() {
  editingCategoryId = null;
  document.getElementById("categoryModalTitle").textContent = "Add Category";
  document.getElementById("categoryName").value = "";
  document.getElementById("categoryColor").value = "#007bff";
  categoryModal.classList.add("show");
}

window.showAddCategoryModal = showAddCategoryModal;

function showEditCategoryModal(cat) {
  editingCategoryId = cat.id;
  document.getElementById("categoryModalTitle").textContent = "Edit Category";
  document.getElementById("categoryName").value = cat.name;
  document.getElementById("categoryColor").value = cat.color;
  categoryModal.classList.add("show");
}

window.showEditCategoryModal = showEditCategoryModal;

function closeCategoryModal() {
  editingCategoryId = null;
  categoryModal.classList.remove("show");
}

window.closeCategoryModal = closeCategoryModal;

/* category save */
categoryForm.addEventListener("submit", async e => {
  e.preventDefault();

  const name = document.getElementById("categoryName").value.trim();
  const color = document.getElementById("categoryColor").value;

  if (!name) return showAlert("Name required");

  try {
    let res;

    if (!editingCategoryId) {
      res = await fetch("/api/admin/categories", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, color })
      });
    } else {
      res = await fetch(`/api/admin/categories/${editingCategoryId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, color })
      });
    }

    if (!res.ok) throw new Error(await res.text());

    showAlert(editingCategoryId ? "Category updated" : "Category added");
    await fetchCategories();
    closeCategoryModal();
  } catch (err) {
    console.error(err);
    showAlert("Save failed: " + err.message);
  }
});

/* delete category */
async function deleteCategory(id) {
  try {
    const res = await fetch(`/api/admin/categories/${id}`, { method: "DELETE" });
    if (!res.ok) throw new Error(await res.text());

    showAlert("Category deleted");
    await fetchCategories();
  } catch (err) {
    console.error(err);
    showAlert("Delete failed: " + err.message);
  }
}

/* ---------------- SEARCH ---------------- */
function applySearch() {
  const q = searchInput.value.trim().toLowerCase();
  const activeSection = document.querySelector(".nav-btn.active")?.dataset.section || "users";

  if (activeSection === "users") {
    const filtered = !q
      ? allUsers
      : allUsers.filter(u =>
          (u.email || "").toLowerCase().includes(q) ||
          ((u.first_name || "") + " " + (u.last_name || "")).toLowerCase().includes(q) ||
          (u.role || "").toLowerCase().includes(q)
        );

    renderUsers(filtered);
  } else {
    const filtered = !q
      ? allCategories
      : allCategories.filter(c =>
          (c.name || "").toLowerCase().includes(q)
        );

    renderCategories(filtered);
  }
}

searchInput.addEventListener("input", applySearch);

/* ---------------- INIT ---------------- */
async function init() {
  await loadCurrentAdmin();
  await Promise.all([fetchUsers(), fetchCategories()]);
  activateSection("users");
}

init();
