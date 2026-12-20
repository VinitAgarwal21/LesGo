import { useEffect, useState } from 'react';
import { ArrowDownRight, ArrowUpRight, Bell, CalendarDays, Check, Compass, MapPin, Plus, Search, Users, X } from 'lucide-react';

const categories = ['All', 'OUTDOORS', 'FOOD', 'CULTURE', 'SPORTS', 'OTHER'];
const tokenKey = 'lesgo.accessToken';
const userKey = 'lesgo.user';

async function request(path, options = {}) {
  const token = localStorage.getItem(tokenKey);
  const response = await fetch(path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const body = await response.json();
      message = body.message || message;
      if (body.validationErrors) message = Object.values(body.validationErrors).join('. ');
    } catch { /* Response may have no JSON body. */ }
    throw new Error(message);
  }
  return response.status === 204 ? null : response.json();
}

function displayDate(value) {
  return new Intl.DateTimeFormat(undefined, { weekday: 'short', month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }).format(new Date(value));
}

export default function App() {
  const [activities, setActivities] = useState([]);
  const [category, setCategory] = useState('All');
  const [query, setQuery] = useState('');
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem(userKey)); } catch { return null; }
  });
  const [authOpen, setAuthOpen] = useState(false);
  const [createOpen, setCreateOpen] = useState(false);
  const [requestsActivity, setRequestsActivity] = useState(null);
  const [joinRequests, setJoinRequests] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [notice, setNotice] = useState('');

  async function loadActivities() {
    setLoading(true);
    try {
      setActivities(await request('/api/events'));
      setNotice('');
    } catch (error) {
      setNotice(error.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { loadActivities(); }, []);

  const visibleActivities = activities.filter((activity) => {
    const matchesCategory = category === 'All' || activity.category === category;
    const searchText = `${activity.title} ${activity.description} ${activity.city || ''} ${activity.locationName}`.toLowerCase();
    return matchesCategory && searchText.includes(query.toLowerCase());
  });

  function signOut() {
    localStorage.removeItem(tokenKey);
    localStorage.removeItem(userKey);
    setUser(null);
  }

  async function handleAuth(mode, values) {
    const path = mode === 'register' ? '/api/auth/register' : '/api/auth/login';
    const body = mode === 'register'
      ? { name: values.name, email: values.email, password: values.password, city: values.city || null }
      : { email: values.email, password: values.password };
    const result = await request(path, { method: 'POST', body: JSON.stringify(body) });
    localStorage.setItem(tokenKey, result.accessToken);
    localStorage.setItem(userKey, JSON.stringify(result.user));
    setUser(result.user);
    setAuthOpen(false);
    setNotice(`Welcome${result.user.name ? `, ${result.user.name.split(' ')[0]}` : ''}.`);
  }

  async function handleCreate(values) {
    const payload = {
      ...values,
      latitude: Number(values.latitude),
      longitude: Number(values.longitude),
      maxParticipants: Number(values.maxParticipants),
      startTime: new Date(values.startTime).toISOString(),
      endTime: new Date(values.endTime).toISOString(),
    };
    await request('/api/events', { method: 'POST', body: JSON.stringify(payload) });
    setCreateOpen(false);
    setNotice('Your activity is live.');
    await loadActivities();
  }

  async function requestToJoin(activity) {
    if (!user) {
      setAuthOpen(true);
      return;
    }
    try {
      await request(`/api/events/${activity.id}/join-requests`, { method: 'POST', body: JSON.stringify({ message: '' }) });
      setNotice(`Request sent for “${activity.title}”.`);
    } catch (error) {
      setNotice(error.message);
    }
  }

  async function showJoinRequests(activity) {
    try {
      setJoinRequests(await request(`/api/events/${activity.id}/join-requests`));
      setRequestsActivity(activity);
    } catch (error) {
      setNotice(error.message);
    }
  }

  async function reviewJoinRequest(joinRequestId, decision) {
    try {
      await request(`/api/join-requests/${joinRequestId}`, { method: 'PATCH', body: JSON.stringify({ decision }) });
      await showJoinRequests(requestsActivity);
      await loadActivities();
    } catch (error) {
      setNotice(error.message);
    }
  }

  useEffect(() => {
    if (!user) {
      setNotifications([]);
      return;
    }

    async function loadNotifications() {
      try {
        setNotifications(await request('/api/notifications'));
      } catch {
        setNotifications([]);
      }
    }

    loadNotifications();
    const interval = window.setInterval(loadNotifications, 15000);
    return () => window.clearInterval(interval);
  }, [user]);

  async function markNotificationRead(notificationId) {
    try {
      await request(`/api/notifications/${notificationId}/read`, { method: 'PATCH' });
      setNotifications((current) => current.map((item) => item.id === notificationId ? { ...item, readAt: new Date().toISOString() } : item));
    } catch (error) {
      setNotice(error.message);
    }
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="wordmark" href="#top" aria-label="LesGo home"><span className="wordmark-mark">L</span>lesgo<span className="wordmark-period">.</span></a>
        <nav className="top-nav" aria-label="Main navigation"><a className="active" href="#discover">Discover</a><a href="#about">How it works</a></nav>
        <div className="account-actions">
          {user ? <><button className="notification-button" onClick={() => setNotificationsOpen((open) => !open)} aria-label="Notifications"><Bell size={17} /><span>{notifications.filter((item) => !item.readAt).length}</span></button><span className="user-greeting">Hey, {user.name?.split(' ')[0]}</span><button className="text-button" onClick={signOut}>Log out</button></> : <button className="text-button" onClick={() => setAuthOpen(true)}>Log in</button>}
          <button className="create-button" onClick={() => user ? setCreateOpen(true) : setAuthOpen(true)}><Plus size={16} strokeWidth={2.6} /><span>Host a plan</span></button>
        </div>
      </header>

      <main id="top">
        <section className="hero" aria-labelledby="hero-title">
          <div className="hero-copy">
            <p className="eyebrow"><span className="live-dot" /> REAL PLANS. RIGHT AROUND YOU.</p>
            <h1 id="hero-title">Good things<br />happen <em>together.</em></h1>
            <p className="hero-subtitle">Find a little adventure in your own city. Show up curious, leave with a story.</p>
            <a className="hero-link" href="#discover">Find your next plan <ArrowDownRight size={17} /></a>
          </div>
          <div className="hero-image" role="img" aria-label="Friends exploring a city together">
            <div className="image-note"><span className="note-icon"><Compass size={17} /></span><span><b>Your city, unlocked</b><small>Little plans, big memories</small></span><ArrowUpRight size={17} /></div>
            <span className="hero-image-caption">01 / OUT THERE IS BETTER</span>
          </div>
          <div className="hero-index"><span>01</span><i /><span>03</span></div>
        </section>

        <section id="discover" className="discover-section">
          <div className="section-heading">
            <div><p className="eyebrow">THE CITY IS YOURS</p><h2>Plans worth <em>leaving home for.</em></h2></div>
            <div className="search-box"><Search size={17} /><input value={query} onChange={(event) => setQuery(event.target.value)} aria-label="Search activities" placeholder="Try a neighborhood, a mood..." /></div>
          </div>
          <div className="filter-row">
            <div className="category-filters" role="group" aria-label="Filter by category">
              {categories.map((item) => <button key={item} className={category === item ? 'filter-chip selected' : 'filter-chip'} onClick={() => setCategory(item)}>{item === 'All' ? 'Everything' : item.charAt(0) + item.slice(1).toLowerCase()}</button>)}
            </div>
            <span className="result-count">{visibleActivities.length} {visibleActivities.length === 1 ? 'plan' : 'plans'} to explore</span>
          </div>

          {notice && <div className={notice.includes('failed') || notice.includes('Error') ? 'notice error' : 'notice'} role="status">{notice}<button onClick={() => setNotice('')} aria-label="Dismiss message"><X size={15} /></button></div>}
          {loading ? <div className="empty-state"><span className="loader" /><p>Finding the good stuff...</p></div> : visibleActivities.length ? (
            <div className="activity-grid">
              {visibleActivities.map((activity, index) => <article className={`activity-card card-${index % 3}`} key={activity.id}>
                <div className={`activity-art art-${activity.category.toLowerCase()}`}>
                  <span className="activity-category">{activity.category}</span>
                  <span className="art-stamp">{String(index + 1).padStart(2, '0')}</span>
                  <div className="art-lines" aria-hidden="true" />
                </div>
                <div className="activity-content">
                  <p className="activity-date"><CalendarDays size={14} /> {displayDate(activity.startTime)}</p>
                  <h3>{activity.title}</h3>
                  <p className="activity-description">{activity.description}</p>
                  <div className="activity-meta"><span><MapPin size={14} /> {activity.locationName}{activity.city ? `, ${activity.city}` : ''}</span><span><Users size={14} /> {activity.availableSlots} spots</span></div>
                  <button className="join-button" onClick={() => user?.id === activity.creatorId ? showJoinRequests(activity) : requestToJoin(activity)}>{user?.id === activity.creatorId ? 'Manage requests' : 'Request to join'} <ArrowUpRight size={15} /></button>
                </div>
              </article>)}
            </div>
          ) : <div className="empty-state"><div className="empty-icon"><Compass size={23} /></div><h3>No plans just yet.</h3><p>Be the first to make one. Your city is waiting.</p><button className="create-button" onClick={() => user ? setCreateOpen(true) : setAuthOpen(true)}><Plus size={16} /> Host a plan</button></div>}
        </section>

        <section id="about" className="closing-band"><span className="closing-symbol">L<span>.</span></span><div><p className="eyebrow">A CITY IS MADE OF PEOPLE</p><h2>Make room for<br /><em>the unexpected.</em></h2></div><p className="closing-copy">A coffee walk. A gallery detour. The kind of Tuesday you’ll remember on Friday.</p><a href="#discover" className="round-link" aria-label="Explore plans"><ArrowUpRight size={22} /></a></section>
      </main>
      <footer className="footer"><a className="wordmark small" href="#top">lesgo<span className="wordmark-period">.</span></a><span>Made for getting out there.</span><span>© LesGo 2026</span></footer>

      {authOpen && <AuthDialog onClose={() => setAuthOpen(false)} onSubmit={handleAuth} />}
      {createOpen && <CreateDialog onClose={() => setCreateOpen(false)} onSubmit={handleCreate} />}
      {requestsActivity && <RequestsDialog activity={requestsActivity} requests={joinRequests} onClose={() => setRequestsActivity(null)} onReview={reviewJoinRequest} />}
      {notificationsOpen && <aside className="notification-panel" aria-label="Notifications"><div className="notification-panel-heading"><b>Notifications</b><button onClick={() => setNotificationsOpen(false)} aria-label="Close notifications"><X size={15} /></button></div>{notifications.length ? notifications.map((notification) => <button className={notification.readAt ? 'notification-row read' : 'notification-row'} key={notification.id} onClick={() => markNotificationRead(notification.id)}><span><b>{notification.title}</b><small>{notification.message}</small></span>{!notification.readAt && <i />}</button>) : <div className="notification-empty">Nothing new yet.</div>}</aside>}
    </div>
  );
}

function DialogFrame({ title, description, onClose, children }) {
  return <div className="dialog-backdrop" onMouseDown={(event) => event.target === event.currentTarget && onClose()}><section className="dialog" role="dialog" aria-modal="true" aria-labelledby="dialog-title"><button className="dialog-close" onClick={onClose} aria-label="Close"><X size={18} /></button><p className="eyebrow">LESGO / YOUR NEXT CHAPTER</p><h2 id="dialog-title">{title}</h2><p className="dialog-description">{description}</p>{children}</section></div>;
}

function AuthDialog({ onClose, onSubmit }) {
  const [mode, setMode] = useState('login');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    const values = Object.fromEntries(new FormData(event.currentTarget));
    try { await onSubmit(mode, values); } catch (err) { setError(err.message); } finally { setBusy(false); }
  }
  return <DialogFrame title={mode === 'login' ? 'Welcome back.' : 'Come on in.'} description="A few details, then you’re out the door." onClose={onClose}>
    <form className="form-stack" onSubmit={submit}>
      {mode === 'register' && <label>Your name<input name="name" autoComplete="name" required minLength="2" /></label>}
      <label>Email address<input name="email" type="email" autoComplete="email" required /></label>
      <label>Password<input name="password" type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} minLength="8" required /></label>
      {mode === 'register' && <label>Your city <span className="optional">OPTIONAL</span><input name="city" autoComplete="address-level2" /></label>}
      {error && <p className="form-error" role="alert">{error}</p>}
      <button className="submit-button" disabled={busy}>{busy ? 'One moment...' : mode === 'login' ? 'Log in' : 'Create my account'} <ArrowUpRight size={16} /></button>
    </form>
    <p className="mode-switch">{mode === 'login' ? 'New around here?' : 'Already part of the crew?'} <button onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); }}>{mode === 'login' ? 'Make an account' : 'Log in'}</button></p>
  </DialogFrame>;
}

function CreateDialog({ onClose, onSubmit }) {
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    const values = Object.fromEntries(new FormData(event.currentTarget));
    try { await onSubmit(values); } catch (err) { setError(err.message); } finally { setBusy(false); }
  }
  return <DialogFrame title="Start a good thing." description="Give your neighbors a reason to say yes." onClose={onClose}>
    <form className="form-stack create-form" onSubmit={submit}>
      <label>What are we doing?<input name="title" maxLength="160" placeholder="Sunset walk at the waterfront" required /></label>
      <label>Tell us a little more<textarea name="description" rows="3" required /></label>
      <div className="field-row"><label>Category<select name="category" required><option value="OUTDOORS">Outdoors</option><option value="FOOD">Food</option><option value="CULTURE">Culture</option><option value="SPORTS">Sports</option><option value="OTHER">Other</option></select></label><label>Group size<input name="maxParticipants" type="number" min="1" max="500" defaultValue="8" required /></label></div>
      <label>Meet at<input name="locationName" required placeholder="Riverside Park entrance" /></label>
      <label>City<input name="city" /></label>
      <div className="field-row"><label>Latitude<input name="latitude" type="number" step="any" min="-90" max="90" required placeholder="40.7128" /></label><label>Longitude<input name="longitude" type="number" step="any" min="-180" max="180" required placeholder="-74.0060" /></label></div>
      <div className="field-row"><label>Starts<input name="startTime" type="datetime-local" required /></label><label>Ends<input name="endTime" type="datetime-local" required /></label></div>
      {error && <p className="form-error" role="alert">{error}</p>}
      <button className="submit-button" disabled={busy}>{busy ? 'Publishing...' : 'Publish this plan'} <Check size={16} /></button>
    </form>
  </DialogFrame>;
}

function RequestsDialog({ activity, requests, onClose, onReview }) {
  return <DialogFrame title="Your people." description={`Requests for ${activity.title}.`} onClose={onClose}>
    {requests.length ? <div className="requests-list">{requests.map((joinRequest) => <div className="request-row" key={joinRequest.id}><div><b>{joinRequest.requesterId.slice(0, 8)}</b><small>{joinRequest.message || 'Ready to join'} · {joinRequest.status.toLowerCase()}</small></div>{joinRequest.status === 'PENDING' && <div className="request-actions"><button onClick={() => onReview(joinRequest.id, 'APPROVE')}>Approve</button><button onClick={() => onReview(joinRequest.id, 'REJECT')}>Decline</button></div>}</div>)}</div> : <div className="requests-empty"><Users size={20} /><p>No requests yet. Good plans find their people.</p></div>}
  </DialogFrame>;
}