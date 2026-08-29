document.addEventListener('DOMContentLoaded', () => {
    // API endpoints
    const API_BASE = '/api';

    // State cache
    let currentPatientsTree = null;
    let currentInOrderPatients = [];
    let currentQueue = [];
    let currentStack = [];
    let selectedPatientForLinkedList = null;

    // DOM Elements
    const navItems = document.querySelectorAll('.nav-item');
    const tabPanels = document.querySelectorAll('.tab-panel');

    // Init App
    initNavigation();
    initModals();
    initForms();
    refreshAllData();
    setInterval(refreshAllData, 2500);

    // --- 1. Navigation Tab Handling ---
    function initNavigation() {
        navItems.forEach(item => {
            item.addEventListener('click', () => {
                const targetTab = item.getAttribute('data-tab');
                navItems.forEach(n => n.classList.remove('active'));
                tabPanels.forEach(p => p.classList.remove('active'));

                item.classList.add('active');
                document.getElementById(targetTab).classList.add('active');
            });
        });
    }

    // --- 2. Data Fetching & State Sync ---
    async function refreshAllData() {
        try {
            // Stats
            const statsRes = await fetch(`${API_BASE}/stats`);
            if (statsRes.ok) {
                const stats = await statsRes.json();
                document.getElementById('stat-bst-count').textContent = stats.totalPatients;
                document.getElementById('stat-queue-count').textContent = stats.queueLength;
                document.getElementById('stat-stack-count').textContent = stats.stackDepth;

                document.getElementById('badge-bst').textContent = stats.totalPatients;
                document.getElementById('badge-queue').textContent = stats.queueLength;
                document.getElementById('badge-stack').textContent = stats.stackDepth;
            }

            // Patients (BST)
            const patientsRes = await fetch(`${API_BASE}/patients`);
            if (patientsRes.ok) {
                const data = await patientsRes.json();
                currentPatientsTree = data.tree;
                currentInOrderPatients = data.inOrder || [];
                renderBST(data.tree);
                renderInOrderList(data.inOrder);
                populatePatientDropdowns(data.inOrder);
            }

            // Emergency Queue
            const queueRes = await fetch(`${API_BASE}/queue`);
            if (queueRes.ok) {
                currentQueue = await queueRes.json();
                renderQueue(currentQueue);
            }

            // Treatment Stack
            const stackRes = await fetch(`${API_BASE}/stack`);
            if (stackRes.ok) {
                currentStack = await stackRes.json();
                renderStack(currentStack);
            }

            // Logs
            const logsRes = await fetch(`${API_BASE}/logs`);
            if (logsRes.ok) {
                const logs = await logsRes.json();
                renderLogs(logs);
            }

            // Update Linked List View if patient selected
            if (selectedPatientForLinkedList && currentInOrderPatients.length > 0) {
                const updated = currentInOrderPatients.find(p => p.patientId === selectedPatientForLinkedList.patientId);
                if (updated) {
                    selectedPatientForLinkedList = updated;
                    renderLinkedList(updated);
                }
            } else if (currentInOrderPatients.length > 0 && !selectedPatientForLinkedList) {
                selectedPatientForLinkedList = currentInOrderPatients[0];
                renderLinkedList(selectedPatientForLinkedList);
            }

        } catch (err) {
            console.error('Failed to sync system state:', err);
        }
    }

    // --- 3. Render BST Visualizer ---
    function renderBST(treeNode) {
        const container = document.getElementById('bst-tree-render');
        if (!treeNode || treeNode === 'null' || !treeNode.patient) {
            container.innerHTML = '<div class="empty-state">Tree is empty. Register a patient to build BST.</div>';
            return;
        }
        container.innerHTML = '';
        container.appendChild(buildTreeNodeDOM(treeNode));
    }

    function buildTreeNodeDOM(node) {
        if (!node || !node.patient) return document.createTextNode('');

        const wrapper = document.createElement('div');
        wrapper.className = 'tree-node-wrapper';

        const card = document.createElement('div');
        card.className = 'tree-node-card';
        card.innerHTML = `
            <div class="tree-node-id">ID #${node.patient.patientId}</div>
            <div class="tree-node-name">${escapeHTML(node.patient.patientName)}</div>
        `;
        card.addEventListener('click', () => {
            showToast(`BST Node #${node.patient.patientId}: ${node.patient.patientName} (${node.patient.medicalCondition})`);
        });

        wrapper.appendChild(card);

        if (node.left || node.right) {
            const children = document.createElement('div');
            children.className = 'tree-children';
            if (node.left) children.appendChild(buildTreeNodeDOM(node.left));
            if (node.right) children.appendChild(buildTreeNodeDOM(node.right));
            wrapper.appendChild(children);
        }

        return wrapper;
    }

    // --- 4. Render In-Order Traversal List ---
    function renderInOrderList(patients) {
        const container = document.getElementById('bst-inorder-list');
        if (!patients || patients.length === 0) {
            container.innerHTML = '<div class="empty-state">No patient records in BST.</div>';
            return;
        }

        container.innerHTML = patients.map(p => `
            <div class="patient-card-item">
                <span class="patient-id-badge">ID #${p.patientId}</span>
                <div class="patient-info-main">
                    <div class="patient-name-title">${escapeHTML(p.patientName)}</div>
                    <div class="patient-meta">Age: ${p.age} | ${escapeHTML(p.medicalCondition)} | 📞 ${escapeHTML(p.contactNumber)}</div>
                </div>
                <span class="triage-badge triage-${p.triageLevel}">${p.triageLevel}</span>
                <div style="margin-left:0.75rem; display:flex; gap:0.4rem;">
                    <button class="btn btn-outline btn-sm delete-patient-btn" data-id="${p.patientId}">🗑️</button>
                </div>
            </div>
        `).join('');

        // Attach delete listeners
        container.querySelectorAll('.delete-patient-btn').forEach(btn => {
            btn.addEventListener('click', async (e) => {
                e.stopPropagation();
                const id = btn.getAttribute('data-id');
                if (confirm(`Are you sure you want to delete Patient #${id} from the Binary Search Tree?`)) {
                    await deletePatientFromBST(id);
                }
            });
        });
    }

    async function deletePatientFromBST(id) {
        try {
            const res = await fetch(`${API_BASE}/patients?id=${id}`, { method: 'DELETE' });
            const data = await res.json();
            if (res.ok) {
                showToast(data.message);
                refreshAllData();
            } else {
                showToast(data.error, true);
            }
        } catch (err) {
            showToast('Error deleting patient from BST', true);
        }
    }

    // --- 5. Render Emergency Queue (FIFO) ---
    function renderQueue(queueItems) {
        const container = document.getElementById('queue-visual-render');
        if (!queueItems || queueItems.length === 0) {
            container.innerHTML = '<div class="empty-state">🎉 Emergency Queue is currently EMPTY! No waiting patients.</div>';
            return;
        }

        let html = '';
        queueItems.forEach((p, idx) => {
            const positionTag = idx === 0 ? '<span class="tag tag-amber" style="position:absolute; top:-10px; right:10px;">FRONT (NEXT TO TREAT)</span>' : '';
            html += `
                <div class="queue-node-card">
                    ${positionTag}
                    <div class="patient-name-title" style="font-size:1.1rem; color:#fff;">${escapeHTML(p.patientName)}</div>
                    <div style="color:var(--amber-light); font-weight:700; font-size:0.9rem; margin-top:0.2rem;">ID #${p.patientId}</div>
                    <div style="color:var(--text-secondary); font-size:0.8rem; margin:0.4rem 0;">${escapeHTML(p.medicalCondition)}</div>
                    <span class="triage-badge triage-${p.triageLevel}">${p.triageLevel}</span>
                </div>
            `;
            if (idx < queueItems.length - 1) {
                html += `<div class="queue-arrow">➔</div>`;
            }
        });
        container.innerHTML = html;
    }

    // --- 6. Render Treatment Stack (LIFO) ---
    function renderStack(stackItems) {
        const container = document.getElementById('stack-visual-render');
        if (!stackItems || stackItems.length === 0) {
            container.innerHTML = '<div class="empty-state">No completed treatment records in Stack.</div>';
            return;
        }

        container.innerHTML = stackItems.map((item, idx) => `
            <div class="stack-node-card ${idx === 0 ? 'top-item' : ''}">
                <div>
                    ${idx === 0 ? '<span class="tag tag-purple" style="margin-bottom:0.4rem; display:inline-block;">TOP OF STACK (LIFO)</span>' : ''}
                    <div style="font-weight:700; color:#fff; font-size:1rem;">${escapeHTML(item.treatmentId)} — ${escapeHTML(item.patientName)} (ID #${item.patientId})</div>
                    <div style="font-size:0.85rem; color:var(--purple-light);">${escapeHTML(item.treatmentDetails)}</div>
                    <div style="font-size:0.75rem; color:var(--text-muted);">Attending: ${escapeHTML(item.doctorName)} | ${escapeHTML(item.timestamp)}</div>
                </div>
            </div>
        `).join('');
    }

    // --- 7. Render Patient Visit Singly Linked List ---
    function renderLinkedList(patient) {
        if (!patient) return;

        const titleEl = document.getElementById('linkedlist-title');
        titleEl.textContent = `Visit History for Patient #${patient.patientId}: ${patient.patientName}`;

        const container = document.getElementById('linkedlist-visual-render');
        const visits = patient.visitHistory || [];

        if (visits.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    No visit records in Singly Linked List for Patient #${patient.patientId}.<br>
                    Click "+ Add Visit Record" to insert a new node into the list.
                </div>`;
            return;
        }

        let html = `<div style="font-weight:700; color:var(--cyan-light); margin-right:0.5rem;">HEAD ➔</div>`;

        visits.forEach((v, idx) => {
            html += `
                <div class="ll-node-card">
                    <div style="display:flex; justify-content:space-between; align-items:center;">
                        <span class="patient-id-badge">${escapeHTML(v.visitId)}</span>
                        <button class="btn btn-outline btn-sm delete-visit-btn" data-visitid="${v.visitId}">🗑️</button>
                    </div>
                    <div style="color:#fff; font-weight:600; margin-top:0.5rem;">${escapeHTML(v.diagnosis)}</div>
                    <div style="font-size:0.8rem; color:var(--cyan-light);">${escapeHTML(v.treatment)}</div>
                    <div style="font-size:0.75rem; color:var(--text-muted); margin-top:0.3rem;">${escapeHTML(v.doctorName)} | 📅 ${escapeHTML(v.visitDate)}</div>
                </div>
            `;
            html += `<div class="ll-pointer">➔</div>`;
        });

        html += `<div style="font-weight:700; color:var(--text-muted); margin-left:0.5rem;">NULL</div>`;
        container.innerHTML = html;

        // Delete Visit listeners
        container.querySelectorAll('.delete-visit-btn').forEach(btn => {
            btn.addEventListener('click', async () => {
                const visitId = btn.getAttribute('data-visitid');
                if (confirm(`Remove Visit ${visitId} from Singly Linked List?`)) {
                    await removeVisitFromLinkedList(patient.patientId, visitId);
                }
            });
        });
    }

    async function removeVisitFromLinkedList(patientId, visitId) {
        try {
            const res = await fetch(`${API_BASE}/visits?patientId=${patientId}&visitId=${visitId}`, { method: 'DELETE' });
            const data = await res.json();
            if (res.ok) {
                showToast(data.message);
                refreshAllData();
            } else {
                showToast(data.error, true);
            }
        } catch (err) {
            showToast('Error removing visit from linked list', true);
        }
    }

    // --- 8. Helper Functions & Populators ---
    function populatePatientDropdowns(patients) {
        const selectLinkedList = document.getElementById('select-patient-linkedlist');
        const selectEnqueue = document.getElementById('select-enqueue-patient');

        const optionsHtml = patients.map(p => `
            <option value="${p.patientId}">ID #${p.patientId} - ${escapeHTML(p.patientName)} (${p.triageLevel})</option>
        `).join('');

        if (selectLinkedList) {
            const currentVal = selectLinkedList.value;
            selectLinkedList.innerHTML = optionsHtml;
            if (currentVal && patients.some(p => p.patientId == currentVal)) {
                selectLinkedList.value = currentVal;
            }
        }

        if (selectEnqueue) {
            selectEnqueue.innerHTML = optionsHtml;
        }
    }

    document.getElementById('select-patient-linkedlist').addEventListener('change', (e) => {
        const pid = parseInt(e.target.value);
        const p = currentInOrderPatients.find(x => x.patientId === pid);
        if (p) {
            selectedPatientForLinkedList = p;
            renderLinkedList(p);
        }
    });

    // --- 9. Form Submissions ---
    function initForms() {
        // Form: Add Patient to BST
        document.getElementById('form-add-patient').addEventListener('submit', async (e) => {
            e.preventDefault();
            const payload = {
                patientId: document.getElementById('inp-patient-id').value,
                patientName: document.getElementById('inp-patient-name').value,
                age: document.getElementById('inp-patient-age').value,
                contactNumber: document.getElementById('inp-patient-contact').value,
                medicalCondition: document.getElementById('inp-patient-condition').value,
                triageLevel: document.getElementById('inp-patient-triage').value
            };

            try {
                const res = await fetch(`${API_BASE}/patients`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                const data = await res.json();
                if (res.ok) {
                    showToast('✅ ' + data.message);
                    closeAllModals();
                    document.getElementById('form-add-patient').reset();
                    refreshAllData();
                } else {
                    showToast('❌ ' + data.error, true);
                }
            } catch (err) {
                showToast('❌ Failed to insert patient into BST', true);
            }
        });

        // Form: Search BST
        document.getElementById('btn-search-exec').addEventListener('click', async () => {
            const id = document.getElementById('inp-search-id').value;
            if (!id) return;
            const resultBox = document.getElementById('search-result-box');
            resultBox.innerHTML = '<div style="color:var(--text-muted);">Searching BST...</div>';

            try {
                const res = await fetch(`${API_BASE}/patients/search?id=${id}`);
                const data = await res.json();
                if (data.found) {
                    const p = data.patient;
                    resultBox.innerHTML = `
                        <div class="patient-card-item" style="border-color:var(--cyan-light);">
                            <span class="patient-id-badge">ID #${p.patientId}</span>
                            <div class="patient-info-main">
                                <div class="patient-name-title">${escapeHTML(p.patientName)}</div>
                                <div class="patient-meta">Age: ${p.age} | ${escapeHTML(p.medicalCondition)}</div>
                            </div>
                            <span class="triage-badge triage-${p.triageLevel}">${p.triageLevel}</span>
                        </div>
                    `;
                } else {
                    resultBox.innerHTML = `<div style="color:var(--rose-main); font-weight:600;">${data.message}</div>`;
                }
            } catch (err) {
                resultBox.innerHTML = `<div style="color:var(--rose-main);">Error performing search</div>`;
            }
        });

        // Action: Enqueue Patient
        document.getElementById('form-enqueue').addEventListener('submit', async (e) => {
            e.preventDefault();
            const patientId = document.getElementById('select-enqueue-patient').value;
            try {
                const res = await fetch(`${API_BASE}/queue`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ action: 'enqueue', patientId })
                });
                const data = await res.json();
                if (res.ok) {
                    showToast('✅ ' + data.message);
                    closeAllModals();
                    refreshAllData();
                } else {
                    showToast('❌ ' + data.error, true);
                }
            } catch (err) {
                showToast('❌ Failed to enqueue patient', true);
            }
        });

        // Action: Dequeue Patient (Treat Next)
        document.getElementById('btn-dequeue-action').addEventListener('click', async () => {
            if (currentQueue.length === 0) {
                showToast('⚠️ Emergency Queue is empty! No patients waiting to be treated.', true);
                return;
            }

            const doctor = prompt('Enter Attending Doctor Name:', 'Dr. Hanoof Nizam');
            const details = prompt('Enter Emergency Treatment Details:', 'Administered Nebulizer therapy & IV Saline Drip');

            try {
                const res = await fetch(`${API_BASE}/queue`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ action: 'dequeue', doctorName: doctor, treatmentDetails: details })
                });
                const data = await res.json();
                if (res.ok) {
                    showToast('🩺 ' + data.message);
                    refreshAllData();
                } else {
                    showToast('❌ ' + data.error, true);
                }
            } catch (err) {
                showToast('❌ Dequeue operation failed', true);
            }
        });

        // Action: Pop Stack
        document.getElementById('btn-pop-stack-action').addEventListener('click', async () => {
            if (currentStack.length === 0) {
                showToast('⚠️ Treatment Stack is empty! No records to pop.', true);
                return;
            }

            try {
                const res = await fetch(`${API_BASE}/stack`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ action: 'pop' })
                });
                const data = await res.json();
                if (res.ok) {
                    showToast('📤 Popped treatment ' + data.treatment.treatmentId);
                    refreshAllData();
                } else {
                    showToast('❌ ' + data.error, true);
                }
            } catch (err) {
                showToast('❌ Pop operation failed', true);
            }
        });

        // Form: Add Visit to Linked List
        document.getElementById('form-add-visit').addEventListener('submit', async (e) => {
            e.preventDefault();
            if (!selectedPatientForLinkedList) {
                showToast('Please select a patient first', true);
                return;
            }

            const payload = {
                patientId: selectedPatientForLinkedList.patientId,
                visitDate: document.getElementById('inp-visit-date').value,
                doctorName: document.getElementById('inp-visit-doctor').value,
                diagnosis: document.getElementById('inp-visit-diagnosis').value,
                treatment: document.getElementById('inp-visit-treatment').value
            };

            try {
                const res = await fetch(`${API_BASE}/visits`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });
                const data = await res.json();
                if (res.ok) {
                    showToast('🔗 ' + data.message);
                    closeAllModals();
                    document.getElementById('form-add-visit').reset();
                    refreshAllData();
                } else {
                    showToast('❌ ' + data.error, true);
                }
            } catch (err) {
                showToast('❌ Failed to add visit record', true);
            }
        });
    }

    // --- 10. Modals Control ---
    function initModals() {
        document.getElementById('btn-add-patient-modal').addEventListener('click', () => openModal('modal-add-patient'));
        document.getElementById('btn-search-patient-modal').addEventListener('click', () => openModal('modal-search-patient'));
        document.getElementById('btn-enqueue-modal').addEventListener('click', () => openModal('modal-enqueue'));
        document.getElementById('btn-add-visit-modal').addEventListener('click', () => openModal('modal-add-visit'));

        document.querySelectorAll('.modal-close, .modal-close-btn').forEach(btn => {
            btn.addEventListener('click', closeAllModals);
        });

        document.querySelectorAll('.modal-overlay').forEach(overlay => {
            overlay.addEventListener('click', (e) => {
                if (e.target === overlay) closeAllModals();
            });
        });
    }

    function openModal(id) {
        closeAllModals();
        document.getElementById(id).classList.add('active');
    }

    function closeAllModals() {
        document.querySelectorAll('.modal-overlay').forEach(m => m.classList.remove('active'));
    }

    // --- 11. Render System Logs ---
    function renderLogs(logs) {
        const body = document.getElementById('console-log-body');
        body.innerHTML = logs.map(l => `<div class="log-entry">${escapeHTML(l)}</div>`).join('');
    }

    // --- 12. Utilities ---
    function showToast(message, isError = false) {
        const container = document.getElementById('toast-container');
        const toast = document.createElement('div');
        toast.className = 'toast';
        if (isError) toast.style.borderColor = 'var(--rose-main)';
        toast.textContent = message;
        container.appendChild(toast);
        setTimeout(() => toast.remove(), 4000);
    }

    function escapeHTML(str) {
        if (!str) return '';
        return str.replace(/[&<>'"]/g, 
            tag => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[tag] || tag)
        );
    }
});
