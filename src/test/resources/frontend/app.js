(function () {
    // "Banco" em memória do front
    const db = {
        users: [],       // {id, name, email, login, password}
        tasks: [],       // {id, title, status, ownerId, assigneeId}
        session: null    // {userId, token, login}
    };
    let userSeq = 1;
    let taskSeq = 1;

    // Util
    const findByLogin = (login) => db.users.find(u => u.login === login);
    const emailExists = (email) => db.users.some(u => u.email.toLowerCase() === email.toLowerCase());
    const el = (id) => document.getElementById(id);
    const setText = (id, txt, color) => {
        const e = el(id);
        e.textContent = txt || '';
        if (color) e.style.color = color;
    };
    const renderTasks = () => {
        const tbody = el('tasksBody');
        if (!tbody) return;
        tbody.innerHTML = '';
        db.tasks.forEach(t => {
            const tr = document.createElement('tr');
            tr.innerHTML = `<td>${t.id}</td><td>${t.title}</td><td>${t.status}</td><td>${t.ownerId}</td><td>${t.assigneeId ?? ''}</td>`;
            tbody.appendChild(tr);
        });
    };

    // Validação RN02
    function validateTitle(value) {
        if (!value || value.trim().length === 0) {
            return 'Título obrigatório.';
        }
        if (value.length > 100) {
            return 'Título excede o limite de 100 caracteres.';
        }
        return null;
    }

    // Cadastro
    const registerForm = el('registerForm');
    const regMsg = el('regMsg');
    if (registerForm) {
        registerForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const name = el('regNome').value.trim();
            const email = el('regEmail').value.trim();
            const login = el('regLogin').value.trim();
            const password = el('regSenha').value;

            if (!name) return setText('regMsg', 'Campo nome obrigatório.', '#f87171');
            if (!email) return setText('regMsg', 'Campo e-mail obrigatório.', '#f87171');
            if (!login) return setText('regMsg', 'Campo login obrigatório.', '#f87171');
            if (!password) return setText('regMsg', 'Campo senha obrigatório.', '#f87171');
            if (emailExists(email)) return setText('regMsg', 'E-mail já cadastrado.', '#f87171');

            db.users.push({ id: userSeq++, name, email, login, password });
            setText('regMsg', 'Usuário cadastrado com sucesso.', '#34d399');
            console.log(db.users);
        });
    }

    // Login
    const loginForm = el('loginForm');
    const loginMsg = el('loginMsg');
    if (loginForm) {
        loginForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const login = el('loginUser').value.trim();
            const pass = el('loginPass').value;
            const u = findByLogin(login);
            if (!u || u.password !== pass) {
                return setText('loginMsg', 'Credenciais inválidas.', '#f87171');
            }
            const token = btoa(`${u.id}:${u.login}:${Date.now()}`);
            db.session = { userId: u.id, token, login: u.login };
            setText('loginMsg', 'Login realizado com sucesso.', '#34d399');

            // Exibe dashboard
            el('secRegLogin').style.display = 'none';
            el('secDashboard').style.display = '';
            setText('welcome', `Bem-vindo, ${u.name}! (login: ${u.login})`, '#e5e7eb');
        });
    }

    // Criação de tarefa e conclusão
    const tituloEl = el('titulo');
    const btnCriar = el('btnCriar');
    const tituloError = el('tituloError');
    const taskForm = el('taskForm');
    const taskMsg = el('taskMsg');

    function updateTitleState() {
        if (!tituloEl) return;
        const error = validateTitle(tituloEl.value);
        if (error) {
            tituloError.textContent = error;
            btnCriar.disabled = true;
        } else {
            tituloError.textContent = '';
            btnCriar.disabled = false;
        }
    }
    if (tituloEl) {
        tituloEl.addEventListener('input', updateTitleState);
        tituloEl.addEventListener('blur', updateTitleState);
        updateTitleState();
    }

    if (taskForm) {
        taskForm.addEventListener('submit', (e) => {
            e.preventDefault();
            if (!db.session) {
                return setText('taskMsg', 'Necessário login.', '#f87171');
            }
            const error = validateTitle(tituloEl.value);
            if (error) {
                tituloError.textContent = error;
                btnCriar.disabled = true;
                setText('taskMsg', 'Correção necessária antes de enviar.', '#f87171');
                return;
            }
            const title = tituloEl.value;
            const ownerId = db.session.userId;
            const assigneeId = Number(el('assigneeId').value) || null;
            const task = { id: taskSeq++, title, status: 'NOVA', ownerId, assigneeId };
            db.tasks.push(task);
            setText('taskMsg', `Tarefa criada (ID ${task.id}).`, '#34d399');
            el('taskIdDone').value = String(task.id);
            renderTasks();
        });

        el('btnConcluir').addEventListener('click', () => {
            if (!db.session) return setText('taskMsg', 'Necessário login.', '#f87171');
            const id = Number(el('taskIdDone').value);
            const t = db.tasks.find(tt => tt.id === id);
            if (!t) return setText('taskMsg', 'Tarefa não encontrada.', '#f87171');
            t.status = 'CONCLUIDA';
            setText('taskMsg', `Tarefa ${t.id} marcada como concluída.`, '#34d399');
            renderTasks();
        });
    }

    // Relatório por usuário (assignee)
    const btnGerarRelatorio = el('btnGerarRelatorio');
    const reportArea = el('reportArea');
    if (btnGerarRelatorio) {
        btnGerarRelatorio.addEventListener('click', () => {
            const uid = Number(el('reportUserId').value);
            const items = db.tasks.filter(t => t.assigneeId === uid);
            const json = JSON.stringify({ userId: uid, tasks: items }, null, 2);
            reportArea.textContent = json;
        });
    }

    // Exportar PDF (simulado com Blob)
    const btnExportarPdf = el('btnExportarPdf');
    const exportMsg = el('exportMsg');
    if (btnExportarPdf) {
        btnExportarPdf.addEventListener('click', () => {
            if (!reportArea.textContent || reportArea.textContent.trim().length === 0) {
                return setText('exportMsg', 'Gere um relatório antes de exportar.', '#f87171');
            }
            const periodo = el('periodo').value;
            const content = `Relatório (últimos ${periodo} dias)\n\n${reportArea.textContent}`;
            const blob = new Blob([content], { type: 'application/pdf' });
            const url = URL.createObjectURL(blob);

            const a = document.createElement('a');
            a.href = url;
            a.download = 'relatorio.pdf';
            document.body.appendChild(a);
            a.click();
            document.body.removeChild(a);
            URL.revokeObjectURL(url);

            setText('exportMsg', 'Exportação iniciada (relatorio.pdf).', '#34d399');
        });
    }

    // Render inicial
    renderTasks();
})();