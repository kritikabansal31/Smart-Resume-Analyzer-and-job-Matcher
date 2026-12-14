
/* ════════════════════════════════════════════════
   Smart Resume Analyzer — main.js
   Talks to Java ApiServer at http://localhost:8080
   ════════════════════════════════════════════════ */

const API = 'http://localhost:8080';

/* ── Session ── */
let session = null;
try { session = JSON.parse(sessionStorage.getItem('session')); } catch(e) {}

/* ── Ranking mode ── */
let rankingMode = 'all';

/* ── API helpers ── */
async function apiPost(url, data) {
  try {
    const res = await fetch(API + url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    return await res.json();
  } catch(e) {
    return { error: 'Could not connect to the Java API server. Make sure start_api.bat is running.' };
  }
}

async function apiGet(url) {
  try {
    const res = await fetch(API + url);
    return await res.json();
  } catch(e) {
    return { error: 'Could not connect to the Java API server. Make sure start_api.bat is running.' };
  }
}

/* ── Page router ── */
function showPage(id) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-a').forEach(a => a.classList.remove('active'));

  document.getElementById('page-' + id).classList.add('active');

  const navEl = document.getElementById('nav-' + id);
  if (navEl) navEl.classList.add('active');

  const loaders = {
    jobs: renderJobs,
    match: loadMatchPage,
    history: loadHistory,
    resume: loadResumeForm,
    ranking: loadRankingPage
  };

  if (loaders[id]) loaders[id]();
}

/* ── Nav visibility ── */
function refreshNav() {
  const loggedIn = !!session;

  ['resume', 'jobs', 'match', 'history', 'ranking', 'logout'].forEach(id => {
    const el = document.getElementById('nav-' + id);
    if (el) el.classList.toggle('hidden', !loggedIn);
  });

  ['register', 'login'].forEach(id => {
    const el = document.getElementById('nav-' + id);
    if (el) el.classList.toggle('hidden', loggedIn);
  });
}

/* ── Alert helper ── */
function alert$(id, msg, type) {
  const el = document.getElementById(id);
  if (!el) return;
  el.innerHTML = msg ? `<div class="alert alert-${type}">${msg}</div>` : '';
}

function setBtn(id, label, disabled) {
  const btn = document.getElementById(id);
  if (!btn) return;
  btn.textContent = label;
  btn.disabled = disabled;
}

/* ── HTML escaping helper ── */
function escapeHTML(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[ch]));
}

/* ══════════════ REGISTER ═════════════════════════ */
async function doRegister() {
  const name = document.getElementById('regName').value.trim();
  const email = document.getElementById('regEmail').value.trim().toLowerCase();
  const pass = document.getElementById('regPass').value.trim();

  alert$('regAlert', '', '');

  if (!name)
    return alert$('regAlert', 'Full name cannot be empty.', 'error');

  if (!email.includes('@') || !email.includes('.'))
    return alert$('regAlert', 'Invalid email format. Must contain @ and a valid domain.', 'error');

  if (pass.length < 5)
    return alert$('regAlert', 'Password must be at least 5 characters.', 'error');

  if (!/[A-Z]/.test(pass))
    return alert$('regAlert', 'Password must contain at least 1 uppercase letter.', 'error');

  if (!/[0-9]/.test(pass))
    return alert$('regAlert', 'Password must contain at least 1 number.', 'error');

  if (!/[^A-Za-z0-9]/.test(pass))
    return alert$('regAlert', 'Password must contain at least 1 special character (@, #, $, !).', 'error');

  setBtn('btnRegister', 'Creating…', true);

  const res = await apiPost('/api/register', { name, email, password: pass });

  setBtn('btnRegister', 'Create Account', false);

  if (res.error) {
    alert$('regAlert', res.error, 'error');
  } else {
    alert$('regAlert', res.message + ' Redirecting to login…', 'success');
    setTimeout(() => showPage('login'), 1800);
  }
}

/* ══════════════ LOGIN ════════════════════════════ */
async function doLogin() {
  const email = document.getElementById('loginEmail').value.trim().toLowerCase();
  const pass = document.getElementById('loginPass').value.trim();

  alert$('loginAlert', '', '');

  if (!email.includes('@') || !email.includes('.'))
    return alert$('loginAlert', 'Invalid email format.', 'error');

  setBtn('btnLogin', 'Logging in…', true);

  const res = await apiPost('/api/login', { email, password: pass });

  setBtn('btnLogin', 'Login', false);

  if (res.error) {
    alert$('loginAlert', res.error, 'error');
  } else {
    session = {
      candidateId: res.candidateId,
      name: res.name,
      email: res.email
    };

    sessionStorage.setItem('session', JSON.stringify(session));
    refreshNav();
    showPage('home');
  }
}

/* ══════════════ LOGOUT ═══════════════════════════ */
function doLogout() {
  session = null;
  sessionStorage.removeItem('session');
  refreshNav();
  showPage('home');
}

/* ══════════════ RESUME — load form ═══════════════ */
async function loadResumeForm() {
  if (!session) return;

  alert$('resumeAlert', '', '');

  const res = await apiGet(`/api/resume?candidateId=${session.candidateId}`);

  if (res.error) return;

  document.getElementById('resName').value = res.resumeName || '';
  document.getElementById('resEmail').value = res.resumeEmail || '';
  document.getElementById('resPhone').value = res.phone || '';
  document.getElementById('resLocation').value = res.location || '';
  document.getElementById('resSkills').value = res.skills || '';
  document.getElementById('resObjective').value = res.objective || '';
  document.getElementById('resEducation').value = res.education || '';
  document.getElementById('resExperience').value = res.experience || '';
  document.getElementById('resProjects').value = res.projects || '';
  document.getElementById('resCerts').value = res.certifications || '';
}

/* ══════════════ RESUME — save ════════════════════ */
async function doSaveResume() {
  if (!session) return;

  alert$('resumeAlert', '', '');

  const skills = document.getElementById('resSkills').value.trim();

  if (!skills)
    return alert$('resumeAlert', 'Skills field is required for job matching.', 'error');

  setBtn('btnSaveResume', 'Saving…', true);

  const res = await apiPost('/api/resume', {
    candidateId: session.candidateId,
    resumeName: document.getElementById('resName').value,
    resumeEmail: document.getElementById('resEmail').value,
    phone: document.getElementById('resPhone').value,
    location: document.getElementById('resLocation').value,
    skills,
    objective: document.getElementById('resObjective').value,
    education: document.getElementById('resEducation').value,
    experience: document.getElementById('resExperience').value,
    projects: document.getElementById('resProjects').value,
    certifications: document.getElementById('resCerts').value
  });

  setBtn('btnSaveResume', '💾 Save Resume', false);

  if (res.error) {
    alert$('resumeAlert', res.error, 'error');
  } else {
    alert$('resumeAlert', '✅ ' + res.message, 'success');
  }
}

/* ══════════════ JOBS — post ══════════════════════ */
async function doPostJob() {
  const title = document.getElementById('jobTitle').value.trim();
  const skills = document.getElementById('jobSkills').value.trim();
  const desc = document.getElementById('jobDesc').value.trim();

  alert$('jobAlert', '', '');

  if (!title)
    return alert$('jobAlert', 'Job title is required.', 'error');

  if (!skills)
    return alert$('jobAlert', 'Required skills are required.', 'error');

  setBtn('btnPostJob', 'Posting…', true);

  const res = await apiPost('/api/jobs', {
    jobTitle: title,
    requiredSkills: skills,
    description: desc
  });

  setBtn('btnPostJob', 'Post Job', false);

  if (res.error) {
    alert$('jobAlert', res.error, 'error');
  } else {
    alert$('jobAlert', '✅ ' + res.message, 'success');

    document.getElementById('jobTitle').value = '';
    document.getElementById('jobSkills').value = '';
    document.getElementById('jobDesc').value = '';

    renderJobs();
  }
}

/* ══════════════ JOBS — render list ═══════════════ */
async function renderJobs() {
  const el = document.getElementById('jobList');
  if (!el) return;

  el.innerHTML = '<p class="muted">Loading…</p>';

  const jobs = await apiGet('/api/jobs');

  if (!Array.isArray(jobs)) {
    el.innerHTML = `<div class="alert alert-error">${escapeHTML(jobs.error || 'Failed to load jobs.')}</div>`;
    return;
  }

  if (jobs.length === 0) {
    el.innerHTML = '<p class="muted">No jobs posted yet.</p>';
    return;
  }

  el.innerHTML = jobs.map(j => `
    <div class="job-item" style="cursor:default">
      <div>
        <div class="job-title">${escapeHTML(j.jobTitle)}</div>
        <div class="job-skills">🛠 ${escapeHTML(j.requiredSkills)}</div>
      </div>
      <span class="job-id">ID #${escapeHTML(j.id)}</span>
    </div>
  `).join('');
}

/* ══════════════ MATCH — load page ════════════════ */
let selectedJob = null;

async function loadMatchPage() {
  const listEl = document.getElementById('matchJobList');
  const btn = document.getElementById('btnRunMatch');

  document.getElementById('matchResult').innerHTML = '';
  alert$('matchAlert', '', '');

  btn.classList.add('hidden');
  selectedJob = null;

  listEl.innerHTML = '<p class="muted">Loading…</p>';

  const jobs = await apiGet('/api/jobs');

  if (!Array.isArray(jobs)) {
    listEl.innerHTML = `<div class="alert alert-error">${escapeHTML(jobs.error || 'Failed to load jobs.')}</div>`;
    return;
  }

  if (jobs.length === 0) {
    listEl.innerHTML = '<div class="alert alert-info">No jobs available. Post a job first.</div>';
    return;
  }

  listEl.innerHTML = jobs.map(j => `
    <div class="job-item" id="mj-${j.id}"
         onclick="pickJob(${j.id}, '${esc(j.jobTitle)}', '${esc(j.requiredSkills)}')">
      <div>
        <div class="job-title">${escapeHTML(j.jobTitle)}</div>
        <div class="job-skills">🛠 ${escapeHTML(j.requiredSkills)}</div>
      </div>
      <span class="job-id">ID #${escapeHTML(j.id)}</span>
    </div>
  `).join('');
}

function pickJob(id, title, skills) {
  document.querySelectorAll('#matchJobList .job-item').forEach(el => {
    el.classList.remove('selected');
  });

  document.getElementById('mj-' + id).classList.add('selected');

  selectedJob = { id, title, skills };

  document.getElementById('matchResult').innerHTML = '';
  alert$('matchAlert', '', '');

  const btn = document.getElementById('btnRunMatch');
  btn.classList.remove('hidden');
  btn.textContent = `🎯 Match Against "${title}"`;
}

/* ══════════════ MATCH — run ══════════════════════ */
async function doRunMatch() {
  if (!selectedJob || !session) return;

  alert$('matchAlert', '', '');
  setBtn('btnRunMatch', 'Matching…', true);

  const res = await apiPost('/api/match', {
    candidateId: session.candidateId,
    jobId: selectedJob.id
  });

  setBtn('btnRunMatch', `🎯 Match Against "${selectedJob.title}"`, false);

  if (res.error) {
    alert$('matchAlert', res.error, 'error');
    return;
  }

  const pct = Math.round(res.matchPercentage);
  const pctColor = pct >= 70 ? '#16a34a' : pct >= 40 ? '#d97706' : '#dc2626';

  document.getElementById('matchResult').innerHTML = `
    <div class="result-card">
      <div class="result-job">${escapeHTML(res.jobTitle)}</div>
      <div class="result-pct" style="color:${pctColor}">${pct}%</div>
      <div class="result-label">Compatibility Score</div>
      <div class="bar-wrap"><div class="bar-fill" style="width:${pct}%"></div></div>
      <div class="result-rows">
        ${rRow('Your Skills', res.resumeSkills || '—', 'badge-blue')}
        ${rRow('Required Skills', res.requiredSkills || '—', 'badge-blue')}
        ${rRow('Matched Skills', res.matchedSkills || 'None', 'badge-green')}
        ${rRow('Missing Skills', res.missingSkills || 'None',
          res.missingSkills === 'None' ? 'badge-green' : 'badge-red')}
      </div>
      <div class="saved-note">✓ Result saved to MySQL database</div>
    </div>`;
}

function rRow(label, value, badge) {
  return `<div class="result-row">
    <span class="rk">${escapeHTML(label)}</span>
    <span class="rv"><span class="badge ${badge}">${escapeHTML(value)}</span></span>
  </div>`;
}

/* ══════════════ HISTORY ══════════════════════════ */
async function loadHistory() {
  if (!session) return;

  const box = document.getElementById('historyContent');
  box.innerHTML = '<p class="muted">Loading…</p>';

  const history = await apiGet(`/api/history?candidateId=${session.candidateId}`);

  if (!Array.isArray(history)) {
    box.innerHTML = `<div class="alert alert-error">${escapeHTML(history.error || 'Failed to load history.')}</div>`;
    return;
  }

  if (history.length === 0) {
    box.innerHTML = '<div class="alert alert-info">No matches recorded yet. Run a match from the Match tab.</div>';
    return;
  }

  const medals = ['🥇', '🥈', '🥉'];

  box.innerHTML = history.map((h, i) => {
    const pct = Math.round(h.matchPercentage);
    const pctColor = pct >= 70 ? '#16a34a' : pct >= 40 ? '#d97706' : '#dc2626';

    return `
      <div class="history-card">
        <div class="hc-top">
          <div>
            <div class="hc-job">${i < 3 ? medals[i] + ' ' : ''}${escapeHTML(h.jobTitle)}</div>
          </div>
          <div class="hc-pct" style="color:${pctColor}">${pct}%</div>
        </div>
        <div class="mini-bar"><div class="mini-fill" style="width:${pct}%"></div></div>
        <div class="hc-row">
          <span class="hc-label">Matched Skills</span>
          <span class="badge badge-green">${escapeHTML(h.matchedSkills)}</span>
        </div>
        <div class="hc-row">
          <span class="hc-label">Missing Skills</span>
          <span class="badge ${h.missingSkills === 'None' ? 'badge-green' : 'badge-red'}">${escapeHTML(h.missingSkills)}</span>
        </div>
      </div>`;
  }).join('');
}

/* ══════════════ RANKING — load page ══════════════ */
async function loadRankingPage() {
  if (!session) return;

  const select = document.getElementById('rankingJobSelect');
  const content = document.getElementById('rankingContent');

  if (!select || !content) return;

  content.innerHTML = '<p class="muted">Loading jobs…</p>';

  const previousJob = select.value;
  const jobs = await apiGet('/api/jobs');

  if (!Array.isArray(jobs)) {
    content.innerHTML = `<div class="alert alert-error">${escapeHTML(jobs.error || 'Failed to load jobs.')}</div>`;
    return;
  }

  if (jobs.length === 0) {
    select.innerHTML = '<option value="">No jobs available</option>';
    content.innerHTML = '<div class="alert alert-info">No jobs posted yet. Post a job first.</div>';
    return;
  }

  select.innerHTML = jobs.map(j => `
    <option value="${escapeHTML(j.id)}">${escapeHTML(j.jobTitle)} (ID #${escapeHTML(j.id)})</option>
  `).join('');

  if (jobs.some(j => String(j.id) === previousJob)) {
    select.value = previousJob;
  }

  await loadRanking();
}

/* ══════════════ RANKING — mode selection ═════════ */
function setRankingMode(mode) {
  rankingMode = mode === 'top5' ? 'top5' : 'all';
  loadRanking();
}

/* ══════════════ RANKING — show candidates ════════ */
async function loadRanking() {
  if (!session) return;

  const select = document.getElementById('rankingJobSelect');
  const content = document.getElementById('rankingContent');
  const minInput = document.getElementById('rankingMinPercentage');

  if (!select || !content || !minInput) return;

  const jobId = select.value;
  const minPercentage = Number(minInput.value);

  if (!jobId) {
    content.innerHTML = '<div class="alert alert-info">Please select a job.</div>';
    return;
  }

  if (!Number.isFinite(minPercentage) || minPercentage < 0 || minPercentage > 100) {
    content.innerHTML = '<div class="alert alert-error">Minimum percentage must be between 0 and 100.</div>';
    return;
  }

  content.innerHTML = '<p class="muted">Loading candidate rankings…</p>';

  const top = rankingMode === 'top5' ? 5 : 0;

  const results = await apiGet(
    `/api/ranking?jobId=${encodeURIComponent(jobId)}&minPercentage=${encodeURIComponent(minPercentage)}&top=${top}`
  );

  if (!Array.isArray(results)) {
    content.innerHTML = `<div class="alert alert-error">${escapeHTML(results.error || 'Failed to load rankings.')}</div>`;
    return;
  }

  if (results.length === 0) {
    content.innerHTML = `
      <div class="alert alert-info">
        No candidates found for this job with the selected filter.
        Candidates must run Match for this job first.
      </div>`;
    return;
  }

  const rows = results.map((candidate, index) => {
    const rank = candidate.rank || index + 1;
    const percentage = Number(candidate.matchPercentage);
    const missingSkills = candidate.missingSkills || 'None';

    return `
      <tr>
        <td><strong>#${escapeHTML(rank)}</strong></td>
        <td>${escapeHTML(candidate.candidateName)}</td>
        <td>${escapeHTML(candidate.email)}</td>
        <td><strong>${Number.isFinite(percentage) ? percentage.toFixed(2) : '0.00'}%</strong></td>
        <td>${escapeHTML(missingSkills)}</td>
      </tr>`;
  }).join('');

  content.innerHTML = `
    <h3>${escapeHTML(results[0].jobTitle || 'Candidate Ranking')}</h3>
    <p class="muted">
      ${rankingMode === 'top5' ? 'Showing Top 5 Candidates' : 'Showing All Candidates'}
      | Minimum Match: ${minPercentage}%
    </p>

    <div style="overflow-x:auto;">
      <table style="width:100%; border-collapse:collapse; text-align:left;">
        <thead>
          <tr>
            <th style="padding:12px;">Rank</th>
            <th style="padding:12px;">Candidate Name</th>
            <th style="padding:12px;">Email</th>
            <th style="padding:12px;">Match %</th>
            <th style="padding:12px;">Missing Skills</th>
          </tr>
        </thead>
        <tbody>
          ${rows}
        </tbody>
      </table>
    </div>

    <p class="muted" style="margin-top:12px;">
      Total candidates displayed: ${results.length}
    </p>`;
}

/* ── Utility ── */

/* ══════════════ EXPORT RANKING AS CSV ═══════════ */
async function exportRankingCSV() {
  if (!session) {
    alert('Please login first.');
    return;
  }

  const jobId = document.getElementById('rankingJobSelect').value;
  const minPercentage = Number(
    document.getElementById('rankingMinPercentage').value
  );

  if (!jobId) {
    alert('Please select a job first.');
    return;
  }

  if (!Number.isFinite(minPercentage) ||
      minPercentage < 0 || minPercentage > 100) {
    alert('Minimum percentage must be between 0 and 100.');
    return;
  }

  const top = rankingMode === 'top5' ? 5 : 0;

  const results = await apiGet(
    `/api/ranking?jobId=${encodeURIComponent(jobId)}&minPercentage=${encodeURIComponent(minPercentage)}&top=${top}`
  );

  if (!Array.isArray(results)) {
    alert(results.error || 'Could not export report.');
    return;
  }

  if (results.length === 0) {
    alert('No ranking data available to export.');
    return;
  }

  const headers = [
    'Rank',
    'Candidate Name',
    'Email',
    'Match Percentage',
    'Missing Skills',
    'Job Title'
  ];

  const csvRows = [
    headers,
    ...results.map(c => [
      c.rank,
      c.candidateName,
      c.email,
      Number(c.matchPercentage).toFixed(2) + '%',
      c.missingSkills || 'None',
      c.jobTitle
    ])
  ];

  const csv = csvRows.map(row =>
    row.map(value =>
      '"' + String(value ?? '').replace(/"/g, '""') + '"'
    ).join(',')
  ).join('\r\n');

  const blob = new Blob(
    ['\uFEFF' + csv],
    { type: 'text/csv;charset=utf-8;' }
  );

  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');

  link.href = url;
  link.download = 'Candidate_Ranking_Report.csv';

  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);

  URL.revokeObjectURL(url);

  alert('CSV Report downloaded successfully!');
}

function esc(s) {
  return (s || '').replace(/'/g, "\\'").replace(/"/g, '&quot;');
}

/* ── Boot ── */
document.addEventListener('DOMContentLoaded', () => {
  refreshNav();
});
