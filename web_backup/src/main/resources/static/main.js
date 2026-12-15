/* ═══════════════════════════════════════════════════════════════
   SMART RESUME ANALYZER  —  main.js
   Pure HTML / CSS / JS  — no libraries
   ═══════════════════════════════════════════════════════════════ */

/* ── Session state ────────────────────────────────────────────── */
let session = null; // { candidateId, name, email }

/* ── API helpers ──────────────────────────────────────────────── */
function get(url) {
  return fetch(url).then(r => r.json());
}

function post(url, body) {
  return fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  }).then(r => r.json());
}

/* ── Alerts ───────────────────────────────────────────────────── */
function alert$(id, msg, type) {
  const el = document.getElementById(id);
  if (!el) return;
  el.innerHTML = msg
    ? `<div class="alert alert-${type}">${msg}</div>`
    : '';
}

/* ── Page router ──────────────────────────────────────────────── */
const pageLoaders = {
  dashboard:  loadDashboard,
  history:    loadHistory,
  rankings:   loadRankingsPage,
  match:      loadMatchPage,
  viewresume: loadViewResume,
  resume:     loadResumeForm,
  export:     loadExport,
};

function go(id) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-link').forEach(n => n.classList.remove('active'));

  const page = document.getElementById('page-' + id);
  const link = document.querySelector(`.nav-link[data-page="${id}"]`);
  if (page) page.classList.add('active');
  if (link) link.classList.add('active');

  if (pageLoaders[id]) pageLoaders[id]();
}

/* ── Session UI ───────────────────────────────────────────────── */
function refreshNav() {
  const loggedIn = !!session;

  const show = ['resume', 'viewresume', 'match', 'history'];
  const hide = ['login', 'register'];

  show.forEach(id => {
    const el = document.querySelector(`.nav-link[data-page="${id}"]`);
    if (el) el.classList.toggle('hidden', !loggedIn);
  });
  hide.forEach(id => {
    const el = document.querySelector(`.nav-link[data-page="${id}"]`);
    if (el) el.classList.toggle('hidden', loggedIn);
  });

  const logoutBtn = document.getElementById('logoutBtn');
  if (logoutBtn) logoutBtn.classList.toggle('hidden', !loggedIn);

  const avatarEl = document.getElementById('userAvatar');
  const nameEl   = document.getElementById('userName');
  const emailEl  = document.getElementById('userEmail');

  if (loggedIn) {
    avatarEl.textContent = session.name.charAt(0).toUpperCase();
    nameEl.textContent   = session.name;
    emailEl.textContent  = session.email;
  } else {
    avatarEl.textContent = '?';
    nameEl.textContent   = 'Not logged in';
    emailEl.textContent  = '';
  }
}

/* ── REGISTER ─────────────────────────────────────────────────── */
async function doRegister() {
  const name  = document.getElementById('regName').value.trim();
  const email = document.getElementById('regEmail').value.trim();
  const pass  = document.getElementById('regPass').value.trim();
  const btn   = document.getElementById('btnRegister');

  alert$('regAlert', '', 'info');
  btn.disabled = true;
  btn.textContent = 'Creating…';

  const res = await post('/api/auth/register', { name, email, password: pass });
  btn.disabled = false;
  btn.textContent = 'Create Account';

  if (res.error) {
    alert$('regAlert', res.error, 'error');
  } else {
    alert$('regAlert', res.message + ' Redirecting to login…', 'success');
    setTimeout(() => go('login'), 1800);
  }
}

/* ── LOGIN ────────────────────────────────────────────────────── */
async function doLogin() {
  const email = document.getElementById('loginEmail').value.trim();
  const pass  = document.getElementById('loginPass').value.trim();
  const btn   = document.getElementById('btnLogin');

  alert$('loginAlert', '', 'info');
  btn.disabled = true;
  btn.textContent = 'Logging in…';

  const res = await post('/api/auth/login', { email, password: pass });
  btn.disabled = false;
  btn.textContent = 'Login';

  if (res.error) {
    alert$('loginAlert', res.error, 'error');
  } else {
    session = { candidateId: res.candidateId, name: res.name, email: res.email };
    refreshNav();
    go('dashboard');
  }
}

/* ── LOGOUT ───────────────────────────────────────────────────── */
function logout() {
  session = null;
  refreshNav();
  go('dashboard');
}

/* ── DASHBOARD ────────────────────────────────────────────────── */
async function loadDashboard() {
  const titleEl    = document.getElementById('dashTitle');
  const jobsEl     = document.getElementById('dashJobs');
  const histCard   = document.getElementById('dashHistoryCard');
  const histBody   = document.getElementById('dashHistoryBody');
  const statJobs   = document.getElementById('statJobs');
  const statMatch  = document.getElementById('statMatches');
  const statBest   = document.getElementById('statBest');

  titleEl.textContent = session ? `Welcome, ${session.name} 👋` : 'Smart Resume Analyzer';

  statJobs.textContent  = '…';
  statMatch.textContent = session ? '…' : '—';
  statBest.textContent  = session ? '…' : '—';
  jobsEl.innerHTML      = '<p class="muted">Loading…</p>';

  const jobs = await get('/api/jobs');
  statJobs.textContent = jobs.length;

  if (jobs.length === 0) {
    jobsEl.innerHTML = '<p class="muted">No active jobs posted yet.</p>';
  } else {
    jobsEl.innerHTML = jobs.map(j => `
      <div class="job-item" style="cursor:default">
        <div>
          <div class="job-item-title">${j.jobTitle}</div>
          <div class="job-item-skills">🛠 ${j.requiredSkills || '—'}</div>
        </div>
        <div class="job-item-id">ID #${j.id}</div>
      </div>`).join('');
  }

  if (!session) { histCard.classList.add('hidden'); return; }

  const history = await get(`/api/match/history/${session.candidateId}`);
  statMatch.textContent = history.length;

  if (history.length > 0) {
    const best = history.reduce((a, b) => a.matchPercentage > b.matchPercentage ? a : b);
    statBest.textContent = Math.round(best.matchPercentage) + '%';
    histCard.classList.remove('hidden');
    histBody.innerHTML = history.slice(0, 5).map(h => {
      const pct = Math.round(h.matchPercentage);
      return `<tr>
        <td>${h.jobTitle}</td>
        <td>
          <strong style="color:#1d4ed8">${pct}%</strong>
          <div class="bar-wrap"><div class="bar-fill" style="width:${pct}%"></div></div>
        </td>
        <td><span class="badge ${h.missingSkills === 'None' ? 'badge-green' : 'badge-red'}">${h.missingSkills}</span></td>
      </tr>`;
    }).join('');
  } else {
    statBest.textContent = '—';
    histCard.classList.add('hidden');
  }
}

/* ── RESUME — load existing data into form ────────────────────── */
async function loadResumeForm() {
  if (!session) return;
  alert$('resumeAlert', '', 'info');

  const res = await get(`/api/resume/${session.candidateId}`);
  if (!res || res.error || !res.id) return;

  document.getElementById('resName').value     = res.resumeName     || '';
  document.getElementById('resEmail').value    = res.resumeEmail    || '';
  document.getElementById('resPhone').value    = res.phone          || '';
  document.getElementById('resLocation').value = res.location       || '';
  document.getElementById('resSkills').value   = res.skills         || '';
  document.getElementById('resObjective').value= res.objective      || '';
  document.getElementById('resEducation').value= res.education      || '';
  document.getElementById('resExperience').value= res.experience    || '';
  document.getElementById('resProjects').value = res.projects       || '';
  document.getElementById('resCerts').value    = res.certifications || '';
}

/* ── RESUME — save ────────────────────────────────────────────── */
async function doSaveResume() {
  if (!session) return;
  const btn = document.getElementById('btnSaveResume');
  alert$('resumeAlert', '', 'info');
  btn.disabled = true;
  btn.textContent = 'Saving…';

  const res = await post(`/api/resume/${session.candidateId}`, {
    resumeName:     document.getElementById('resName').value,
    resumeEmail:    document.getElementById('resEmail').value,
    phone:          document.getElementById('resPhone').value,
    location:       document.getElementById('resLocation').value,
    skills:         document.getElementById('resSkills').value,
    objective:      document.getElementById('resObjective').value,
    education:      document.getElementById('resEducation').value,
    experience:     document.getElementById('resExperience').value,
    projects:       document.getElementById('resProjects').value,
    certifications: document.getElementById('resCerts').value,
  });

  btn.disabled = false;
  btn.textContent = 'Save Resume';

  if (res.error) {
    alert$('resumeAlert', res.error, 'error');
  } else {
    alert$('resumeAlert', res.message, 'success');
  }
}

/* ── VIEW RESUME ──────────────────────────────────────────────── */
async function loadViewResume() {
  if (!session) return;
  const box = document.getElementById('viewResumeContent');
  box.innerHTML = '<p class="muted">Loading…</p>';

  const res = await get(`/api/resume/${session.candidateId}`);
  if (!res || res.error || !res.id) {
    box.innerHTML = '<div class="alert alert-info">No resume found. Please fill in your resume first (My Resume).</div>';
    return;
  }

  const rows = [
    ['Name',           res.resumeName],
    ['Email',          res.resumeEmail],
    ['Phone',          res.phone],
    ['Location',       res.location],
    ['Skills',         res.skills],
    ['Objective',      res.objective],
    ['Education',      res.education],
    ['Experience',     res.experience],
    ['Projects',       res.projects],
    ['Certifications', res.certifications],
  ];

  box.innerHTML = rows.map(([k, v]) => `
    <div class="detail-row">
      <span class="detail-key">${k}</span>
      <span class="detail-val ${v ? '' : 'empty'}">${v || '—'}</span>
    </div>`).join('');
}

/* ── POST JOB ─────────────────────────────────────────────────── */
async function doPostJob() {
  const title  = document.getElementById('jobTitle').value.trim();
  const skills = document.getElementById('jobSkills').value.trim();
  const desc   = document.getElementById('jobDesc').value.trim();
  const btn    = document.getElementById('btnPostJob');

  alert$('jobAlert', '', 'info');
  btn.disabled = true;
  btn.textContent = 'Posting…';

  const res = await post('/api/jobs', { jobTitle: title, requiredSkills: skills, description: desc });
  btn.disabled = false;
  btn.textContent = 'Post Job';

  if (res.error) {
    alert$('jobAlert', res.error, 'error');
  } else {
    alert$('jobAlert', res.message, 'success');
    document.getElementById('jobTitle').value  = '';
    document.getElementById('jobSkills').value = '';
    document.getElementById('jobDesc').value   = '';
  }
}

/* ── MATCH PAGE ───────────────────────────────────────────────── */
let _matchSelected = null;

async function loadMatchPage() {
  const listEl  = document.getElementById('matchJobList');
  const resBox  = document.getElementById('matchResultBox');
  const rankBox = document.getElementById('matchRankBox');
  const runBtn  = document.getElementById('btnRunMatch');

  listEl.innerHTML = '<p class="muted">Loading…</p>';
  resBox.innerHTML  = '';
  rankBox.innerHTML = '';
  runBtn.classList.add('hidden');
  _matchSelected = null;

  const jobs = await get('/api/jobs');
  if (jobs.length === 0) {
    listEl.innerHTML = '<div class="alert alert-info">No active jobs. Post a job first.</div>';
    return;
  }

  listEl.innerHTML = jobs.map(j => `
    <div class="job-item" id="mjob-${j.id}"
         onclick="pickMatchJob(${j.id},'${esc(j.jobTitle)}','${esc(j.requiredSkills)}')">
      <div>
        <div class="job-item-title">${j.jobTitle}</div>
        <div class="job-item-skills">🛠 ${j.requiredSkills || '—'}</div>
      </div>
      <div class="job-item-id">ID #${j.id}</div>
    </div>`).join('');
}

function pickMatchJob(id, title, skills) {
  document.querySelectorAll('#matchJobList .job-item').forEach(el => el.classList.remove('selected'));
  document.getElementById('mjob-' + id).classList.add('selected');
  _matchSelected = { id, title, skills };
  document.getElementById('matchResultBox').innerHTML = '';
  document.getElementById('matchRankBox').innerHTML   = '';
  document.getElementById('btnRunMatch').classList.remove('hidden');
  document.getElementById('btnRunMatch').textContent  = `Run Match Against "${title}"`;
}

async function doRunMatch() {
  if (!_matchSelected || !session) return;
  const btn = document.getElementById('btnRunMatch');
  alert$('matchAlert', '', 'info');
  btn.disabled = true;
  btn.textContent = 'Matching…';

  const res = await post('/api/match', {
    candidateId: session.candidateId,
    jobId: _matchSelected.id
  });

  btn.disabled = false;
  btn.textContent = `Run Match Against "${_matchSelected.title}"`;

  if (res.error) {
    alert$('matchAlert', res.error, 'error');
    return;
  }

  const pct = Math.round(res.matchPercentage);
  document.getElementById('matchResultBox').innerHTML = `
    <div class="result-card">
      <div class="result-title">${_matchSelected.title}</div>
      <div class="result-pct">${pct}%</div>
      <div class="bar-wrap"><div class="bar-fill" style="width:${pct}%"></div></div>
      ${resultRow('Your Skills',      res.resumeSkills   || '—', 'badge-blue')}
      ${resultRow('Required Skills',  res.requiredSkills || '—', 'badge-blue')}
      ${resultRow('Matched Skills',   res.matchedSkills  || 'None', 'badge-green')}
      ${resultRow('Missing Skills',   res.missingSkills  || 'None',
                  res.missingSkills === 'None' ? 'badge-green' : 'badge-red')}
      <div class="saved-note">✓ Result saved to database</div>
    </div>`;

  renderRankings(_matchSelected.id, _matchSelected.title, 'matchRankBox');
}

function resultRow(label, value, badgeClass) {
  return `
    <div class="result-row">
      <span class="rk">${label}</span>
      <span class="rv"><span class="badge ${badgeClass}">${value}</span></span>
    </div>`;
}

/* ── MATCH HISTORY ────────────────────────────────────────────── */
async function loadHistory() {
  if (!session) return;
  const box = document.getElementById('historyContent');
  box.innerHTML = '<p class="muted">Loading…</p>';

  const history = await get(`/api/match/history/${session.candidateId}`);
  if (history.length === 0) {
    box.innerHTML = '<div class="alert alert-info">No matches recorded yet. Run a match first (Match Job).</div>';
    return;
  }

  box.innerHTML = history.map(h => {
    const pct = Math.round(h.matchPercentage);
    return `
      <div class="card">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px">
          <div>
            <div style="font-weight:700;color:#1e293b;font-size:.92rem">${h.jobTitle}</div>
            <div style="font-size:.72rem;color:#94a3b8">Candidate: ${h.candidateName}</div>
          </div>
          <div style="font-size:1.6rem;font-weight:800;color:#1d4ed8">${pct}%</div>
        </div>
        <div class="bar-wrap"><div class="bar-fill" style="width:${pct}%"></div></div>
        <div class="detail-row">
          <span class="detail-key">Matched Skills</span>
          <span><span class="badge badge-green">${h.matchedSkills}</span></span>
        </div>
        <div class="detail-row">
          <span class="detail-key">Missing Skills</span>
          <span><span class="badge ${h.missingSkills === 'None' ? 'badge-green' : 'badge-red'}">${h.missingSkills}</span></span>
        </div>
      </div>`;
  }).join('');
}

/* ── RANKINGS PAGE ────────────────────────────────────────────── */
let _rankSelected = null;

async function loadRankingsPage() {
  const listEl  = document.getElementById('rankJobList');
  const rankBox = document.getElementById('rankResultBox');
  const showBtn = document.getElementById('btnShowRankings');

  listEl.innerHTML = '<p class="muted">Loading…</p>';
  rankBox.innerHTML = '';
  showBtn.classList.add('hidden');
  _rankSelected = null;

  const jobs = await get('/api/jobs');
  if (jobs.length === 0) {
    listEl.innerHTML = '<div class="alert alert-info">No active jobs found.</div>';
    return;
  }

  listEl.innerHTML = jobs.map(j => `
    <div class="job-item" id="rjob-${j.id}"
         onclick="pickRankJob(${j.id},'${esc(j.jobTitle)}')">
      <div>
        <div class="job-item-title">${j.jobTitle}</div>
        <div class="job-item-skills">🛠 ${j.requiredSkills || '—'}</div>
      </div>
      <div class="job-item-id">ID #${j.id}</div>
    </div>`).join('');
}

function pickRankJob(id, title) {
  document.querySelectorAll('#rankJobList .job-item').forEach(el => el.classList.remove('selected'));
  document.getElementById('rjob-' + id).classList.add('selected');
  _rankSelected = { id, title };
  document.getElementById('rankResultBox').innerHTML = '';
  const btn = document.getElementById('btnShowRankings');
  btn.classList.remove('hidden');
  btn.textContent = `Show Rankings for "${title}"`;
}

function doShowRankings() {
  if (!_rankSelected) return;
  renderRankings(_rankSelected.id, _rankSelected.title, 'rankResultBox');
}

async function renderRankings(jobId, jobTitle, containerId) {
  const box = document.getElementById(containerId);
  box.innerHTML = '<p class="muted mt-12">Loading rankings…</p>';

  const data = await get(`/api/match/rankings/${jobId}`);
  if (!data || !data.rankings || data.rankings.length === 0) {
    box.innerHTML = '<div class="alert alert-info mt-12">No candidates have matched this job yet.</div>';
    return;
  }

  const medals = ['🥇', '🥈', '🥉'];
  box.innerHTML = `
    <div class="card mt-12">
      <div class="card-title">Rankings — ${jobTitle}</div>
      ${data.rankings.map((r, i) => `
        <div class="rank-card r${r.rank}">
          <div class="rank-medal">${i < 3 ? medals[i] : '#' + r.rank}</div>
          <div class="rank-body">
            <div class="rank-name">${r.candidateName}</div>
            <div class="rank-skills">✅ ${r.matchedSkills} &nbsp;|&nbsp; ❌ ${r.missingSkills}</div>
          </div>
          <div class="rank-pct">${Math.round(r.matchPct)}%</div>
        </div>`).join('')}
    </div>`;
}

/* ── EXPORT CSV ───────────────────────────────────────────────── */
let _csvRows = [];

async function loadExport() {
  const previewEl = document.getElementById('exportPreview');
  const countEl   = document.getElementById('exportCount');
  const dlBtn     = document.getElementById('btnDownload');

  previewEl.innerHTML = '';
  countEl.textContent = 'Loading data…';
  dlBtn.classList.add('hidden');
  _csvRows = [];

  const jobs = await get('/api/jobs');
  for (const job of jobs) {
    const data = await get(`/api/match/rankings/${job.id}`);
    if (data && data.rankings) {
      for (const r of data.rankings) {
        _csvRows.push({
          candidateName:   r.candidateName,
          jobName:         job.jobTitle,
          matchPercentage: Math.round(r.matchPct) + '%',
          matchedSkills:   r.matchedSkills,
          missingSkills:   r.missingSkills,
        });
      }
    }
  }

  if (_csvRows.length === 0) {
    countEl.textContent = '';
    previewEl.innerHTML = '<div class="alert alert-info">No matching results found. Run at least one job match first.</div>';
    return;
  }

  countEl.textContent = _csvRows.length + ' record(s) ready to export.';
  previewEl.innerHTML = `
    <div class="table-wrap">
      <table>
        <thead><tr>
          <th>Candidate</th><th>Job</th><th>Match</th><th>Matched Skills</th><th>Missing Skills</th>
        </tr></thead>
        <tbody>
          ${_csvRows.map(r => `
            <tr>
              <td>${r.candidateName}</td>
              <td>${r.jobName}</td>
              <td><strong style="color:#1d4ed8">${r.matchPercentage}</strong></td>
              <td><span class="badge badge-green">${r.matchedSkills}</span></td>
              <td><span class="badge ${r.missingSkills === 'None' ? 'badge-green' : 'badge-red'}">${r.missingSkills}</span></td>
            </tr>`).join('')}
        </tbody>
      </table>
    </div>`;
  dlBtn.classList.remove('hidden');
}

function doDownload() {
  if (_csvRows.length === 0) return;
  const q    = v => '"' + (v || '').replace(/"/g, '""') + '"';
  const hdr  = 'Candidate Name,Job Name,Match Percentage,Matched Skills,Missing Skills';
  const body = _csvRows.map(r =>
    [r.candidateName, r.jobName, r.matchPercentage, r.matchedSkills, r.missingSkills].map(q).join(',')
  );
  const blob = new Blob([[hdr, ...body].join('\n')], { type: 'text/csv' });
  const url  = URL.createObjectURL(blob);
  const a    = document.createElement('a');
  a.href = url;
  a.download = 'matching_report.csv';
  a.click();
  URL.revokeObjectURL(url);
}

/* ── Utility ──────────────────────────────────────────────────── */
function esc(s) {
  return (s || '').replace(/'/g, "\\'").replace(/"/g, '&quot;');
}

/* ── Init ─────────────────────────────────────────────────────── */
document.addEventListener('DOMContentLoaded', () => {
  refreshNav();
  loadDashboard();
});
