import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import {
  ArrowDownLeft, ArrowLeftRight, ArrowUpRight, Bell, CalendarDays,
  ChevronDown, ChevronLeft, ChevronRight, CreditCard, FileText, Filter,
  LayoutDashboard, LogOut, Menu, MoreHorizontal, Plus, Receipt, Search, Settings,
  ShieldCheck, Sparkles, Target, TrendingDown, TrendingUp, Wallet, X,
} from 'lucide-react'
import { useEffect, useMemo, useState } from 'react'
import { Link, Navigate, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import {
  Area, AreaChart, Bar, BarChart, CartesianGrid, Cell, Pie, PieChart, ResponsiveContainer,
  Tooltip, XAxis, YAxis,
} from 'recharts'
import { useForm } from 'react-hook-form'
import { api, type Account, type Budget, type Category, type Goal, type Transaction, type User, useAuth } from './services/api'
import { transactionSchema, type TransactionForm } from './features/transactions/validation'
import { formatIndianCurrency } from './utils/money'
import type { FormEvent, ReactNode } from 'react'
import './App.css'

const money = formatIndianCurrency

const chartColors = ['#7352B5', '#efa7bb', '#82bf9b', '#efc86e', '#86aed8', '#aba3c8']
const referenceDate = new Date()
const localDateInput = (date: Date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
const TODAY = localDateInput(referenceDate)
const LOCAL_DATETIME_NOW = (() => {
  const date = new Date(referenceDate)
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset())
  return date.toISOString().slice(0, 16)
})()
const DASHBOARD_MONTHS = Array.from({ length: 6 }, (_, index) => {
  const date = new Date(referenceDate.getFullYear(), referenceDate.getMonth() - index, 1)
  return {
    value: `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`,
    label: date.toLocaleString('en-IN', { month: 'long', year: 'numeric' }),
  }
})
const CALENDAR_TODAY = referenceDate
const GOAL_DATE_OPTIONS = [90, 180, 365].map(days => localDateInput(new Date(referenceDate.getTime() + days * 86_400_000)))
const navGroups = [
  { title: 'OVERVIEW', links: [{ label: 'Dashboard', to: '/dashboard', Icon: LayoutDashboard }, { label: 'Transactions', to: '/transactions', Icon: ArrowLeftRight }, { label: 'Accounts', to: '/accounts', Icon: Wallet }, { label: 'Receipt journal', to: '/receipts', Icon: Receipt }] },
  { title: 'PLAN & GROW', links: [{ label: 'Budgets', to: '/budgets', Icon: CreditCard }, { label: 'Savings goals', to: '/goals', Icon: Target }, { label: 'Financial calendar', to: '/calendar', Icon: CalendarDays }, { label: 'Categories', to: '/categories', Icon: MoreHorizontal }] },
  { title: 'YOUR MONEY', links: [{ label: 'Tax centre', to: '/tax', Icon: ShieldCheck }, { label: 'Analytics', to: '/analytics', Icon: TrendingUp }, { label: 'Reports', to: '/reports', Icon: FileText }, { label: 'Documents', to: '/documents', Icon: FileText }, { label: 'Settings', to: '/settings', Icon: Settings }] },
]

function useResource<T>(key: string, url: string) {
  return useQuery({ queryKey: [key], queryFn: async () => (await api.get<T>(url)).data })
}

function App() {
  const { user, loading } = useAuth()
  const location = useLocation()
  if (loading) return <div className="boot-screen"><span className="brand-mark">r.</span><span>Opening your journal…</span></div>
    if (!user && !['/login', '/register', '/'].includes(location.pathname)) return <Navigate to="/login" replace />
  return <Routes>
    <Route path="/" element={user ? <Navigate to="/dashboard" replace /> : <Landing />} />
    <Route path="/login" element={user ? <Navigate to="/dashboard" replace /> : <AuthPage />} />
    <Route path="/register" element={user ? <Navigate to="/dashboard" replace /> : <AuthPage register />} />
    <Route path="/404" element={<NotFound />} />
    <Route path="*" element={user ? <Shell /> : <Navigate to="/login" replace />} />
  </Routes>
}

function Landing() {
  return <div className="landing">
    <header className="landing-nav"><Link className="wordmark" to="/"><span className="brand-mark">r.</span> receipt journal</Link><nav><a href="#features">Features</a><a href="#about">Built for real life</a><Link className="text-link" to="/login">Log in</Link><Link className="button button-purple" to="/register">Get started <ChevronRight size={16} /></Link></nav></header>
    <main>
      <section className="landing-hero">
        <div className="landing-copy"><div className="eyebrow"><span className="eyebrow-dot" /> YOUR MONEY, A LITTLE MORE MINDFUL</div><h1>A clearer picture<br />of <em>every rupee.</em></h1><p>Bring spending, saving and receipts together in one calm little corner of your financial life.</p><div className="hero-actions"><Link className="button button-purple" to="/register">Start your journal <ArrowUpRight size={17} /></Link><Link className="button button-quiet" to="/login">Try the demo <ChevronRight size={16} /></Link></div><div className="trust-note"><ShieldCheck size={16} /> Private by design · No bank connection needed</div></div>
        <div className="hero-illustration" aria-label="Illustration of savings and spending cards">
          <div className="sun-shape" /><svg className="plant plant-one" viewBox="0 0 90 140" aria-hidden="true"><path d="M47 132V63M46 96C18 92 14 74 18 63c21 2 31 16 28 33m1-24c27-7 32-27 28-38-22 8-31 19-28 38m-2 46c-22-2-29-18-27-28 20 1 28 13 27 28m4-16c22-5 28-19 25-29-18 5-27 14-25 29" fill="none" stroke="#719a79" strokeWidth="5" strokeLinecap="round" /><path d="M24 134h48" stroke="#9e795c" strokeWidth="6" strokeLinecap="round" /></svg>
          <div className="float-card balance-float"><div className="float-icon mint-icon"><Wallet size={19} /></div><span className="tiny-label">YOUR BALANCE</span><strong>₹84,250</strong><small className="positive">↗ 12.8% this month</small><div className="mini-bars">{[42, 63, 48, 77, 58, 84, 70, 95, 78, 100, 84, 90].map((h, i) => <i key={i} style={{ height: `${h}%` }} />)}</div></div>
          <div className="float-card receipt-float"><div className="receipt-icon"><Receipt size={19} /></div><div><strong>One less paper receipt</strong><span>Today · Café goodluck</span></div><span className="saved-badge">SAVED</span></div>
          <div className="float-card savings-float"><div className="goal-ring"><Target size={19} /></div><span>TRIP TO KERALA</span><strong>68% there</strong><div className="goal-track"><i /></div><small>₹34,000 of ₹50,000</small></div>
          <svg className="hero-plant" viewBox="0 0 80 125" aria-hidden="true"><path d="M40 118V53m0 43C15 93 9 77 13 65c17 3 28 14 27 31m1-24c23-7 26-23 23-33-18 5-26 16-23 33m-1 35c-20-4-25-16-22-25 17 2 23 12 22 25" fill="none" stroke="#8ba68c" strokeWidth="4" strokeLinecap="round" /></svg>
          <div className="sparkle sparkle-a">✳</div><div className="sparkle sparkle-b">✳</div><span className="hero-caption">A little more in tune, every day.</span>
        </div>
      </section>
      <section id="features" className="landing-features"><div className="section-kicker">A SOFTER WAY TO STAY ON TOP</div><h2>Money feels better when<br />it all <em>makes sense.</em></h2><div className="feature-cards"><Feature icon={<Receipt />} title="Keep every little receipt" text="A tidy home for the purchases you might want to remember." color="rose" /><Feature icon={<Target />} title="Make room for your goals" text="Thoughtful budgets that help you spend with intention." color="mint" /><Feature icon={<Sparkles />} title="See the bigger picture" text="A clear, honest view of where this month's money went." color="butter" /></div></section>
      <section id="about" className="landing-footer"><Link className="wordmark" to="/"><span className="brand-mark">r.</span> receipt journal</Link><p>Spend mindfully. Save smarter.</p><Link to="/register" className="button button-purple">Make it yours <ArrowUpRight size={16} /></Link></section>
    </main>
  </div>
}

function Feature({ icon, title, text, color }: { icon: ReactNode, title: string, text: string, color: string }) {
  return <article className={`feature-card ${color}`}><div className="feature-icon">{icon}</div><h3>{title}</h3><p>{text}</p></article>
}

function AuthPage({ register = false }: { register?: boolean }) {
  const navigate = useNavigate()
  const { signIn, signUp } = useAuth()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(''); setBusy(true)
    const form = Object.fromEntries(new FormData(event.currentTarget).entries())
    try {
      if (register) await signUp(String(form.name), String(form.email), String(form.password))
      else await signIn(String(form.email), String(form.password))
      navigate('/dashboard')
    } catch (e: unknown) {
      setError((e as { response?: { data?: { message?: string } } }).response?.data?.message ?? 'We couldn’t sign you in. Please check your details and try again.')
    } finally { setBusy(false) }
  }
  async function demo() { setError(''); setBusy(true); try { await signIn('demo@receiptjournal.in', 'JournalDemo2026!'); navigate('/dashboard') } catch { setError('The demo account is available when the backend development profile is running.') } finally { setBusy(false) } }
  return <div className="auth-page"><Link to="/" className="wordmark"><span className="brand-mark">r.</span> receipt journal</Link><div className="auth-card"><div className="section-kicker">{register ? 'A GOOD PLACE TO BEGIN' : 'WELCOME BACK'}</div><h1>{register ? 'Your fresh start.' : 'Good to see you.'}</h1><p>{register ? 'Create your private little corner for all things money.' : 'Your money story, right where you left it.'}</p><form onSubmit={submit}>{register && <label>Your name<input name="name" autoComplete="name" placeholder="How should we say hello?" minLength={2} required /></label>}<label>Email address<input name="email" type="email" autoComplete="email" placeholder="you@example.com" required /></label><label>Password<input name="password" type="password" autoComplete={register ? 'new-password' : 'current-password'} placeholder="At least 8 characters" minLength={8} required /></label>{error && <div role="alert" className="form-error">{error}</div>}<button disabled={busy} className="button button-purple form-submit">{busy ? 'One moment…' : register ? 'Create your account' : 'Sign in'} <ChevronRight size={17} /></button></form>{!register && <button className="button button-demo" disabled={busy} onClick={demo}>Explore with the development demo</button>}<div className="auth-bottom">{register ? 'Already keep a journal?' : 'New to Receipt Journal?'} <Link to={register ? '/login' : '/register'}>{register ? 'Sign in' : 'Create your free account'}</Link></div><div className="auth-secure"><ShieldCheck size={15} /> Your financial information stays private.</div></div><div className="auth-decoration"><div className="auth-decoration-note">A calmer way to keep track.<br /><em>One day at a time.</em></div><span className="auth-flower">✳</span></div></div>
}

function Shell() {
  const [open, setOpen] = useState(false)
  const [entry, setEntry] = useState<'transaction' | 'account' | 'budget' | 'goal' | 'category' | null>(null)
  const [dark, setDark] = useState(false)
  const location = useLocation()
  const { user } = useAuth()
  useEffect(() => { document.documentElement.dataset.theme = dark ? 'dark' : 'light' }, [dark])
  const active = navGroups.flatMap(g => g.links).find(l => location.pathname.startsWith(l.to))
  const page = active?.label ?? (location.pathname.startsWith('/tax') ? 'Tax centre' : location.pathname.slice(1).replace(/^\w/, c => c.toUpperCase()))
  const openEntry = (kind: Exclude<typeof entry, null>) => setEntry(kind)
  return <div className="app-shell"><aside className={`sidebar ${open ? 'sidebar-open' : ''}`}><Link className="sidebar-brand" to="/dashboard"><span className="brand-mark">r.</span><span>receipt journal</span></Link><button className="sidebar-close" onClick={() => setOpen(false)} aria-label="Close navigation"><X size={19} /></button><div className="workspace-label">YOUR MONEY, IN ONE PLACE</div><nav className="side-nav">{navGroups.map(group => <div key={group.title}><div className="nav-heading">{group.title}</div>{group.links.map(({ label, to, Icon }) => <Link key={to} to={to} onClick={() => setOpen(false)} className={`nav-link ${location.pathname.startsWith(to) ? 'nav-active' : ''}`}><Icon size={17} strokeWidth={1.8} /><span>{label}</span></Link>)}</div>)}</nav><div className="sidebar-spacer" /><div className="sidebar-tip"><div className="tip-star"><Sparkles size={16} /></div><strong>A small reminder</strong><span>Little steps add up to something lovely.</span><Link to="/goals">Your savings goals <ArrowUpRight size={13} /></Link></div><Link className="user-chip" to="/profile"><span className="avatar">{(user?.name ?? 'J').slice(0, 1).toUpperCase()}</span><span className="user-info"><strong>{user?.name ?? 'My journal'}</strong><small>Personal account</small></span><MoreHorizontal size={19} /></Link></aside><div className="main-column"><header className="topbar"><div className="topbar-left"><button className="mobile-menu" onClick={() => setOpen(true)} aria-label="Open navigation"><Menu size={21} /></button><div className="breadcrumbs"><span>My workspace</span><ChevronRight size={14} /><strong>{page}</strong></div></div><div className="topbar-actions"><label className="search-field"><Search size={16} /><input placeholder="Search anything..." aria-label="Search anything" /><span>⌘ K</span></label><Link className="icon-button notification-button" aria-label="Notifications" to="/notifications"><Bell size={18} /></Link><Link className="avatar top-avatar" aria-label="Open profile" to="/profile">{(user?.name ?? 'J').slice(0, 1).toUpperCase()}</Link></div></header><main className="main-content"><Routes><Route path="/dashboard" element={<Dashboard onAdd={() => openEntry('transaction')} />} /><Route path="/transactions" element={<Transactions onAdd={() => openEntry('transaction')} />} /><Route path="/accounts" element={<Accounts onAdd={() => openEntry('account')} />} /><Route path="/budgets" element={<Budgets onAdd={() => openEntry('budget')} />} /><Route path="/goals" element={<Goals onAdd={() => openEntry('goal')} />} /><Route path="/receipts" element={<ReceiptsPage />} /><Route path="/analytics" element={<Analytics />} /><Route path="/reports" element={<Reports />} /><Route path="/tax/*" element={<Tax />} /><Route path="/categories" element={<Categories onAdd={() => openEntry('category')} />} /><Route path="/calendar" element={<CalendarPage />} /><Route path="/documents" element={<Documents />} /><Route path="/notifications" element={<Notifications />} /><Route path="/settings" element={<SettingsPage dark={dark} setDark={setDark} />} /><Route path="/profile" element={<Profile />} /><Route path="*" element={<NotFound />} /></Routes></main><nav className="mobile-nav">{navGroups[0].links.slice(0, 3).map(({ label, to, Icon }) => <Link key={to} to={to} className={location.pathname.startsWith(to) ? 'mobile-nav-active' : ''}><Icon size={19} /><span>{label === 'Receipt journal' ? 'Receipts' : label}</span></Link>)}<button onClick={() => openEntry('transaction')} className="mobile-add"><Plus size={19} /><span>Add</span></button></nav><button className="floating-add" onClick={() => openEntry('transaction')} aria-label="Add transaction"><Plus size={21} /></button></div>{open && <button className="sidebar-backdrop" onClick={() => setOpen(false)} aria-label="Close navigation" />}{entry === 'transaction' && <QuickAdd onClose={() => setEntry(null)} />}{entry && entry !== 'transaction' && <ResourceEntry kind={entry} onClose={() => setEntry(null)} />}</div>
}

function PageHeader({ eyebrow, title, subtitle, action }: { eyebrow: string, title: string, subtitle: string, action?: ReactNode }) {
  return <div className="page-header"><div><div className="page-eyebrow">{eyebrow}</div><h1>{title}</h1><p>{subtitle}</p></div>{action}</div>
}

function ActionButton({ children = 'Add new', onClick }: { children?: ReactNode, onClick: () => void }) {
  return <button className="button button-purple" onClick={onClick}><Plus size={16} /> {children}</button>
}

function Dashboard({ onAdd }: { onAdd: () => void }) {
  const [month, setMonth] = useState(DASHBOARD_MONTHS[0].value)
  const overview = useResource<{ income: number, expenses: number, savings: number, balance: number, savingsRate: number, monthly: { month: string, income: number, expenses: number }[], categories: { name: string, amount: number }[] }>(`overview-${month}`, `/analytics/overview?month=${month}`)
  const transactions = useResource<Transaction[]>('transactions', '/transactions')
  const budgets = useResource<Budget[]>('budgets', '/budgets')
  const goals = useResource<Goal[]>('goals', '/goals')
  const accounts = useResource<Account[]>('accounts', '/accounts')
  const { user } = useAuth()
  const totals = overview.data
  const wallet = accounts.data?.reduce((sum, account) => sum + account.balance, 0) ?? totals?.balance ?? 0
  const spend = totals?.expenses ?? 0
  const last = transactions.data?.slice(0, 4) ?? []
  return <div className="page-wrap">
    <section className="welcome-banner"><div className="welcome-copy"><div className="welcome-kicker"><span className="welcome-dot" /> YOUR FINANCIAL SNAPSHOT</div><h1>A little more in tune,<br />{greeting()}, {user?.name?.split(' ')[0] ?? 'friend'}.</h1><p>Small, thoughtful choices make a big difference. Here’s how your money is feeling.</p><div className="welcome-controls"><label><CalendarDays size={15} /> <select aria-label="Select month" value={month} onChange={event => setMonth(event.target.value)}>{DASHBOARD_MONTHS.map(m => <option key={m.value} value={m.value}>{m.label}</option>)}</select><ChevronDown size={14} /></label><button onClick={onAdd}><Plus size={15} /> Add something</button></div></div><div className="banner-art"><div className="art-sun" /><svg viewBox="0 0 300 210" role="img" aria-label="Illustration of savings jars"><path d="M108 45c-8-28-30-28-41-22 6 23 19 31 41 22m-6 28c-9-24-30-22-40-14 8 20 21 27 40 14m75-11c14-25 34-17 42-7-10 18-24 23-42 7m2 32c16-18 33-9 37 2-12 13-27 14-37-2" fill="#adcca9"/><path d="M150 123V37" stroke="#819b78" strokeWidth="5" strokeLinecap="round"/><rect x="42" y="106" width="93" height="81" rx="18" fill="#fffdf8" /><path d="M38 115h101" stroke="#a28455" strokeWidth="7" strokeLinecap="round"/><rect x="152" y="90" width="103" height="97" rx="18" fill="#fffdf8" /><path d="M148 100h111" stroke="#ac8d60" strokeWidth="7" strokeLinecap="round"/><circle cx="87" cy="145" r="13" fill="#eed487"/><path d="M199 125h9m-4-4v9" stroke="#85a583" strokeWidth="3" strokeLinecap="round"/><ellipse cx="87" cy="174" rx="30" ry="5" fill="#eee7da"/><ellipse cx="205" cy="174" rx="31" ry="5" fill="#eee7da"/><path d="M61 194h164" stroke="#9e8162" strokeWidth="5" strokeLinecap="round"/></svg><div className="banner-caption">One good choice at a time <Sparkles size={14} /></div></div></section>
    <div className="kpi-grid">{[
      { title: 'Money in', value: totals?.income, color: 'mint', Icon: ArrowDownLeft, note: 'This month so far' },
      { title: 'Money out', value: spend, color: 'rose', Icon: ArrowUpRight, note: 'This month so far' },
      { title: 'Set aside', value: totals?.savings, color: 'lilac', Icon: Sparkles, note: `${totals?.savingsRate ?? 0}% savings rate` },
      { title: 'Across your accounts', value: wallet, color: 'butter', Icon: Wallet, note: `${accounts.data?.length ?? 0} accounts linked` },
    ].map(({ title, value, color, Icon, note }) => <article className={`kpi-card ${color}`} key={title}><div className="kpi-top"><span>{title}</span><div className="kpi-icon"><Icon size={17} /></div></div><strong className="number">{overview.isLoading ? '—' : money(value ?? 0)}</strong><small>{note}</small></article>)}</div>
    <div className="dashboard-grid"><section className="panel cashflow-panel"><div className="panel-heading"><div><h2>Your month, in motion</h2><p>Income and spending as the months pass</p></div><button className="select-button">Last 6 months <ChevronDown size={14} /></button></div>{totals?.monthly?.length ? <div className="chart-area"><ResponsiveContainer width="100%" height="100%"><BarChart data={totals.monthly} barGap={5} margin={{ left: 0, right: 3, top: 10, bottom: 0 }}><CartesianGrid stroke="#f0eef5" vertical={false} /><XAxis dataKey="month" axisLine={false} tickLine={false} tick={{ fontSize: 11, fill: '#858292' }} dy={9} /><YAxis axisLine={false} tickLine={false} tick={{ fontSize: 11, fill: '#858292' }} tickFormatter={v => v >= 1000 ? `${v / 1000}k` : String(v)} width={36} /><Tooltip formatter={(v) => money(Number(v))} contentStyle={{ borderRadius: 12, border: '1px solid #efedf4', fontSize: 12 }} /><Bar dataKey="income" name="Money in" fill="#cab9e8" radius={[4, 4, 0, 0]} maxBarSize={24} /><Bar dataKey="expenses" name="Money out" fill="#efb6c8" radius={[4, 4, 0, 0]} maxBarSize={24} /></BarChart></ResponsiveContainer></div> : <ChartEmpty text={overview.isLoading ? 'Your month is taking shape…' : 'Your income and spending will appear here once you add a transaction.'} /> }<div className="chart-legend"><span><i className="legend-lilac" /> Money in</span><span><i className="legend-rose" /> Money out</span><span className="legend-note">Based on your actual transactions</span></div></section>
      <section className="panel category-panel"><div className="panel-heading"><div><h2>Where it went</h2><p>Your spending, by category</p></div><Link className="panel-link" to="/analytics">Details <ChevronRight size={14} /></Link></div>{totals?.categories?.length ? <><div className="donut-wrap"><ResponsiveContainer width="100%" height={194}><PieChart><Pie data={totals.categories} dataKey="amount" nameKey="name" innerRadius={61} outerRadius={83} paddingAngle={4} stroke="none">{totals.categories.map((row, i) => <Cell key={row.name} fill={chartColors[i % chartColors.length]} />)}</Pie><Tooltip formatter={v => money(Number(v))} /></PieChart></ResponsiveContainer><div className="donut-center"><small>SPENT</small><strong>{money(spend)}</strong><span>this month</span></div></div><div className="category-list">{totals.categories.slice(0, 4).map((category, i) => <div key={category.name}><span><i style={{ background: chartColors[i % chartColors.length] }} />{category.name}</span><strong>{money(category.amount)}</strong></div>)}</div></> : <ChartEmpty text={overview.isLoading ? 'Loading your spending…' : 'Your categories will appear here when you start logging expenses.'} />}</section>
      <section className="panel transactions-panel"><div className="panel-heading"><div><h2>A few recent things</h2><p>Your latest money moments</p></div><Link className="panel-link" to="/transactions">All activity <ChevronRight size={14} /></Link></div>{last.length ? <div className="recent-list">{last.map(t => <TransactionRow key={t.id} transaction={t} />)}</div> : <ChartEmpty text={transactions.isLoading ? 'Loading your latest activity…' : 'Your recent transactions will appear right here.'} />}</section>
      <section className="panel budget-panel"><div className="panel-heading"><div><h2>Gentle guardrails</h2><p>A look at your budget this month</p></div><Link className="panel-link" to="/budgets">Your budgets <ChevronRight size={14} /></Link></div>{budgets.data?.length ? <div className="budget-list">{budgets.data.slice(0, 3).map(b => <BudgetMeter key={b.id} budget={b} />)}</div> : <div className="budget-empty"><div className="empty-illustration">◌</div><strong>Space for a little plan</strong><span>Set a budget that feels right for you.</span><Link to="/budgets">Set your first budget <ChevronRight size={14} /></Link></div>}</section>
      <section className="panel goals-panel"><div className="panel-heading"><div><h2>Slow and steady</h2><p>Your goals are growing</p></div><Link className="panel-link" to="/goals">All goals <ChevronRight size={14} /></Link></div>{goals.data?.length ? goals.data.slice(0, 2).map(goal => <GoalMeter key={goal.id} goal={goal} />) : <div className="goal-illustration"><div className="goal-big-icon"><Target size={21} /></div><strong>Something lovely, in the making</strong><span>Every little bit you save brings your goals closer.</span><Link to="/goals">Create a savings goal <ChevronRight size={14} /></Link></div>}</section>
      <section className="panel bill-panel"><div className="bill-left"><div className="bill-icon"><CalendarDays size={17} /></div><div><h2>Coming up</h2><p>Add recurring payments so the little things never catch you by surprise.</p></div></div><Link to="/calendar">Your financial calendar <ChevronRight size={14} /></Link></section>
    </div>
  </div>
}

function greeting() {
  const hour = referenceDate.getHours()
  return hour < 12 ? 'good morning' : hour < 17 ? 'good afternoon' : 'good evening'
}

function ChartEmpty({ text }: { text: string }) {
  return <div className="chart-empty"><div className="empty-illustration">◌</div><span>{text}</span></div>
}

function TransactionRow({ transaction: t }: { transaction: Transaction }) {
  const income = ['INCOME', 'REFUND'].includes(t.type)
  const icons: Record<string, string> = { Food: '☕', Groceries: '🥑', Transport: '🚇', Shopping: '🛍', Housing: '⌂', Salary: '↗', Entertainment: '♫' }
  return <div className="transaction-row"><div className={`transaction-icon ${income ? 'transaction-income' : ''}`}>{(t.categoryName ? icons[t.categoryName] : undefined) ?? (income ? '↗' : '•')}</div><div className="transaction-main"><strong>{t.title}</strong><span>{t.merchantName || t.categoryName || 'Uncategorised'} · {new Date(t.occurredAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short' })}</span></div><strong className={`transaction-amount ${income ? 'amount-income' : ''}`}>{income ? '+' : '−'}{money(t.amount)}</strong></div>
}

function BudgetMeter({ budget }: { budget: Budget }) {
  const percent = budget.amount > 0 ? Math.min(100, budget.spent / budget.amount * 100) : 0
  return <div className="budget-item"><div className="budget-title"><strong>{budget.name}</strong><span>{money(budget.spent)} <small>of {money(budget.amount)}</small></span></div><div className="progress-track"><span className={percent >= 90 ? 'progress-warn' : ''} style={{ width: `${percent}%` }} /></div><div className="budget-foot"><span>{Math.max(0, budget.amount - budget.spent) > 0 ? `${money(Math.max(0, budget.amount - budget.spent))} left` : 'Over budget'}</span><span>{Math.round(percent)}%</span></div></div>
}

function GoalMeter({ goal }: { goal: Goal }) {
  const percent = goal.targetAmount > 0 ? Math.min(100, goal.savedAmount / goal.targetAmount * 100) : 0
  return <div className="goal-item"><div className="goal-item-top"><div className="goal-badge"><Target size={16} /></div><div><strong>{goal.name}</strong><span>{money(goal.savedAmount)} saved of {money(goal.targetAmount)}</span></div><strong>{Math.round(percent)}%</strong></div><div className="progress-track goal-progress"><span style={{ width: `${percent}%` }} /></div></div>
}

function useAddTransaction() {
  const client = useQueryClient()
  return useMutation({ mutationFn: async (data: TransactionForm) => (await api.post('/transactions', {
    ...data, categoryId: data.categoryId || undefined, destinationAccountId: data.destinationAccountId || undefined,
    currency: 'INR', occurredAt: new Date(data.occurredAt).toISOString(),
  })).data, onSuccess: () => { void client.invalidateQueries() } })
}

function Transactions({ onAdd }: { onAdd: () => void }) {
  const query = useResource<Transaction[]>('transactions', '/transactions')
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('ALL')
  const [error, setError] = useState('')
  const client = useQueryClient()
  const rows = useMemo(() => (query.data ?? []).filter(t => (`${t.title} ${t.categoryName} ${t.merchantName}`).toLowerCase().includes(search.toLowerCase()) && (filter === 'ALL' || t.type === filter)), [query.data, search, filter])
  async function remove(id: string) {
    if (!window.confirm('Delete this transaction? This will update the account balance.')) return
    try { await api.delete(`/transactions/${id}`); await client.invalidateQueries() }
    catch { setError('We couldn’t delete that transaction. Please try again.') }
  }
  return <div className="page-wrap"><PageHeader eyebrow="YOUR MONEY, DAY TO DAY" title="Transactions" subtitle="All the little things, gathered in one place." action={<ActionButton onClick={onAdd}>Add transaction</ActionButton>} />{error && <div role="alert" className="form-error report-error">{error}</div>}<section className="panel table-panel"><div className="table-toolbar"><label className="search-field table-search"><Search size={16} /><input value={search} onChange={e => setSearch(e.target.value)} placeholder="Search transactions..." /></label><label className="filter-select"><Filter size={15} /><select value={filter} onChange={e => setFilter(e.target.value)}><option value="ALL">Every type</option>{['EXPENSE', 'INCOME', 'TRANSFER', 'REFUND', 'INVESTMENT', 'LOAN_PAYMENT'].map(t => <option key={t} value={t}>{t[0] + t.slice(1).toLowerCase().replaceAll('_', ' ')}</option>)}</select></label></div>{query.isLoading ? <TableLoading /> : rows.length ? <div className="table-scroll"><table><thead><tr><th>TRANSACTION</th><th>CATEGORY</th><th>DATE</th><th>ACCOUNT</th><th>AMOUNT</th><th></th></tr></thead><tbody>{rows.map(t => <tr key={t.id}><td><div className="table-transaction"><span className="transaction-icon">{t.type === 'INCOME' ? '↗' : '•'}</span><div><strong>{t.title}</strong><small>{t.merchantName || 'No merchant'}</small></div></div></td><td><span className="category-pill">{t.categoryName ?? 'Uncategorised'}</span></td><td>{new Date(t.occurredAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })}</td><td>{t.accountName ?? '—'}</td><td className={['INCOME', 'REFUND'].includes(t.type) ? 'amount-income' : ''}>{['INCOME', 'REFUND'].includes(t.type) ? '+' : '−'}{money(t.amount)}</td><td><button className="row-delete" onClick={() => void remove(t.id)} aria-label={`Delete ${t.title}`}><X size={16} /></button></td></tr>)}</tbody></table></div> : <EmptyState title={search ? 'Nothing by that name yet' : 'Your first entry is a good place to start'} text={search ? 'Try another search or clear the filters.' : 'Add an income or expense and your journal will start to take shape.'} onAction={onAdd} actionText="Add a transaction" />}</section></div>
}

function TableLoading() { return <div className="skeleton-list" aria-label="Loading transactions">{Array.from({ length: 5 }, (_, i) => <div key={i} className="skeleton-row"><i /><span /><b /></div>)}</div> }

function Accounts({ onAdd }: { onAdd: () => void }) {
  const query = useResource<Account[]>('accounts', '/accounts')
  return <div className="page-wrap"><PageHeader eyebrow="A HOME FOR EVERY RUPEE" title="Your accounts" subtitle="Keep your balances feeling easy to find." action={<ActionButton onClick={onAdd}>Add account</ActionButton>} />{query.isLoading ? <div className="kpi-grid">{[1, 2, 3].map(x => <div className="skeleton-card" key={x} />)}</div> : query.data?.length ? <div className="resource-grid">{query.data.map((a, i) => <article className={`resource-card account-card ${['lilac', 'mint', 'butter', 'rose'][i % 4]}`} key={a.id}><div className="resource-card-top"><div className="resource-icon"><Wallet size={20} /></div><span className="status-tag">{a.type.replaceAll('_', ' ')}</span></div><div className="resource-account-name">{a.name}</div><strong className="resource-amount">{money(a.balance)}</strong><div className="account-card-bottom"><span>Available balance</span><span>{a.currency}</span></div></article>)}</div> : <EmptyState title="A good place to begin" text="Add the accounts and wallets you use to keep your money in view." onAction={onAdd} actionText="Add your first account" />}</div>
}

function Budgets({ onAdd }: { onAdd: () => void }) {
  const query = useResource<Budget[]>('budgets', '/budgets')
  const total = query.data?.reduce((s, b) => s + b.amount, 0) ?? 0
  const spent = query.data?.reduce((s, b) => s + b.spent, 0) ?? 0
  return <div className="page-wrap"><PageHeader eyebrow="A PLAN THAT FEELS LIKE YOURS" title="Your budgets" subtitle="Gentle guardrails, not rules. Find a pace that feels good." action={<ActionButton onClick={onAdd}>Create a budget</ActionButton>} /><div className="summary-strip"><div><small>PLANNED THIS MONTH</small><strong>{money(total)}</strong></div><div><small>SPENT SO FAR</small><strong>{money(spent)}</strong></div><div><small>STILL TO SPEND</small><strong>{money(Math.max(total - spent, 0))}</strong></div></div><section className="panel resource-panel">{query.isLoading ? <TableLoading /> : query.data?.length ? <div className="budget-list large">{query.data.map(b => <BudgetMeter key={b.id} budget={b} />)}</div> : <EmptyState title="A little planning goes a long way" text="Create a monthly spending plan and we’ll gently keep you updated." onAction={onAdd} actionText="Set your first budget" />}</section></div>
}

function Goals({ onAdd }: { onAdd: () => void }) {
  const query = useResource<Goal[]>('goals', '/goals')
  const client = useQueryClient()
  const [error, setError] = useState('')
  async function addContribution(goal: Goal) {
    const amount = window.prompt(`How much would you like to add to ${goal.name}?`)
    if (!amount || !/^(?:0|[1-9]\d*)(?:\.\d{1,2})?$/.test(amount) || !/[1-9]/.test(amount)) return
    try { await api.post(`/goals/${goal.id}/contributions`, { amount, note: 'Personal contribution' }); await client.invalidateQueries({ queryKey: ['goals'] }) }
    catch { setError('We couldn’t add that contribution. Please try again.') }
  }
  return <div className="page-wrap"><PageHeader eyebrow="LITTLE STEPS, LOVELY PLACES" title="Savings goals" subtitle="Give the things you're looking forward to a place to grow." action={<ActionButton onClick={onAdd}>Create a goal</ActionButton>} />{error && <div role="alert" className="form-error report-error">{error}</div>}{query.isLoading ? <div className="resource-grid"><div className="skeleton-card" /><div className="skeleton-card" /></div> : query.data?.length ? <div className="resource-grid">{query.data.map((goal, i) => <article className={`goal-card resource-card ${['lilac', 'mint', 'butter', 'rose'][i % 4]}`} key={goal.id}><div className="goal-card-top"><div className="resource-icon"><Target size={19} /></div><span className="status-tag">{goal.completed ? 'COMPLETE' : 'IN PROGRESS'}</span></div><h2>{goal.name}</h2><div className="goal-card-saved"><strong>{money(goal.savedAmount)}</strong><span>of {money(goal.targetAmount)}</span></div><div className="progress-track goal-progress"><span style={{ width: `${Math.min(100, goal.savedAmount / goal.targetAmount * 100)}%` }} /></div><div className="goal-card-footer"><span>{money(Math.max(goal.targetAmount - goal.savedAmount, 0))} to go</span><button onClick={() => void addContribution(goal)}>Add savings <Plus size={14} /></button></div></article>)}</div> : <EmptyState title="A little something to look forward to" text="Whether it’s a holiday or a rainy-day fund, every little step counts." onAction={onAdd} actionText="Start a savings goal" />}</div>
}

function ReceiptsPage() {
  const receipts = useResource<{ id: string, merchant: string, amount: number, purchasedAt: string, fileName: string, linked: boolean }[]>('receipts', '/receipts')
  const transactions = useResource<Transaction[]>('transactions', '/transactions')
  const client = useQueryClient()
  const [file, setFile] = useState<File>()
  const [merchant, setMerchant] = useState('')
  const [amount, setAmount] = useState('')
  const [purchaseDate, setPurchaseDate] = useState(TODAY)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  async function upload() {
    if (!file) { setError('Choose a receipt photo or PDF first.'); return }
    if (!merchant.trim() || !amount || Number(amount) <= 0) { setError('Add the merchant and total so this receipt is easy to find later.'); return }
    const form = new FormData()
    form.append('file', file)
    form.append('merchant', merchant.trim())
    form.append('amount', amount)
    form.append('purchasedAt', new Date(`${purchaseDate}T12:00:00`).toISOString())
    setBusy(true); setError('')
    try {
      await api.post('/receipts', form)
      await client.invalidateQueries({ queryKey: ['receipts'] })
      setFile(undefined); setMerchant(''); setAmount('')
    } catch (e: unknown) {
      setError((e as { response?: { data?: { message?: string } } }).response?.data?.message ?? 'We couldn’t save that receipt. Check the file and details and try again.')
    } finally { setBusy(false) }
  }
  async function download(id: string, fileName: string) {
    try {
      const { data } = await api.get<Blob>(`/receipts/${id}/file`, { responseType: 'blob' })
      const url = URL.createObjectURL(data)
      const link = document.createElement('a'); link.href = url; link.download = fileName; link.click()
      window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch { setError('We couldn’t open that receipt. Please try again.') }
  }
  async function linkReceipt(receiptId: string, transactionId: string) {
    try {
      if (transactionId) await api.put(`/receipts/${receiptId}/transaction/${transactionId}`)
      else await api.delete(`/receipts/${receiptId}/transaction`)
      await client.invalidateQueries({ queryKey: ['receipts'] })
    } catch { setError('We couldn’t update that receipt link. Please try again.') }
  }
  async function deleteReceipt(id: string) {
    if (!window.confirm('Delete this saved receipt? This can’t be undone.')) return
    try { await api.delete(`/receipts/${id}`); await client.invalidateQueries({ queryKey: ['receipts'] }) }
    catch { setError('We couldn’t delete that receipt. Please try again.') }
  }
  return <div className="page-wrap">
    <PageHeader eyebrow="LITTLE THINGS WORTH KEEPING" title="Receipt journal" subtitle="Keep the receipts you might want to remember, all in one place." />
    <section className="upload-zone">
      <div className="upload-icon"><Receipt size={23} /></div>
      <h2>{busy ? 'Keeping that safe…' : 'Tuck a new receipt in here'}</h2>
      <p>Drop in a photo or PDF. Add the details yourself; nothing is read automatically.</p>
      <div className="receipt-upload-fields">
        <label>Merchant<input value={merchant} onChange={e => setMerchant(e.target.value)} placeholder="e.g. Café Goodluck" maxLength={120} /></label>
        <label>Total (INR)<input type="number" value={amount} onChange={e => setAmount(e.target.value)} placeholder="0.00" min="0.01" step="0.01" /></label>
        <label>Purchase date<input type="date" value={purchaseDate} onChange={e => setPurchaseDate(e.target.value)} max={TODAY} /></label>
      </div>
      <label className="button button-outline receipt-file-label">{file ? file.name : 'Choose a receipt file'}<input type="file" accept="image/jpeg,image/png,image/webp,application/pdf" capture="environment" hidden onChange={e => { setFile(e.target.files?.[0]); setError('') }} /></label>
      <button className="button button-purple receipt-save-button" onClick={() => void upload()} disabled={busy}>{busy ? 'Saving privately…' : 'Save receipt'} <ChevronRight size={15} /></button>
      {error && <span className="receipt-error" role="alert">{error}</span>}
      <span>JPG, PNG, WebP or PDF · Up to 10 MB · Private to your journal</span>
    </section>
    <div className="receipt-section-heading"><h2>Your saved receipts</h2><span>{receipts.data?.length ?? 0} keepsakes</span></div>
    {receipts.isLoading ? <TableLoading /> : receipts.data?.length ? <div className="resource-grid">{receipts.data.map(r => <article className="receipt-card panel" key={r.id}>
      <button className="receipt-preview" onClick={() => void download(r.id, r.fileName)} aria-label={`Download ${r.fileName}`}><Receipt size={26} /><span>{r.fileName.toUpperCase().endsWith('.PDF') ? 'PDF' : 'IMAGE'} · OPEN</span></button>
      <div className="receipt-card-body"><strong>{r.merchant}</strong><span>{new Date(r.purchasedAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })}</span><b>{money(r.amount)}</b>
        <label className="receipt-link-select"><span>{r.linked ? 'Linked to' : 'Link a transaction'}</span><select defaultValue="" aria-label={`Link receipt ${r.fileName}`} onChange={e => void linkReceipt(r.id, e.target.value)}><option value="" disabled>{r.linked ? 'Choose transaction' : 'Not linked yet'}</option>{transactions.data?.map(t => <option value={t.id} key={t.id}>{t.title} · {money(t.amount)}</option>)}</select></label>
        {r.linked && <small className="unmatched-badge">Linked</small>}
        <button className="receipt-delete" onClick={() => void deleteReceipt(r.id)}>Delete receipt</button>
      </div>
    </article>)}</div> : <ChartEmpty text="No saved receipts yet. Add one and it’ll be right here when you need it." />}
  </div>
}

function Analytics() {
  const overview = useResource<{ income: number, expenses: number, savings: number, savingsRate: number, monthly: { month: string, income: number, expenses: number }[], categories: { name: string, amount: number }[] }> ('overview', '/analytics/overview')
  return <div className="page-wrap"><PageHeader eyebrow="THE BIGGER PICTURE" title="Your money, at a glance" subtitle="A thoughtful look at the patterns taking shape." /><div className="kpi-grid analytics-kpis">{[{ title: 'Income this month', value: overview.data?.income, color: 'mint', Icon: TrendingUp }, { title: 'Spending this month', value: overview.data?.expenses, color: 'rose', Icon: TrendingDown }, { title: 'Set aside', value: overview.data?.savings, color: 'lilac', Icon: Sparkles }, { title: 'Your savings rate', value: `${overview.data?.savingsRate ?? 0}%`, color: 'butter', Icon: Wallet }].map(k => <article className={`kpi-card ${k.color}`} key={k.title}><div className="kpi-top"><span>{k.title}</span><div className="kpi-icon"><k.Icon size={17} /></div></div><strong>{typeof k.value === 'number' ? money(k.value) : k.value ?? '—'}</strong><small>Calculated from this month’s activity</small></article>)}</div><section className="panel analytics-chart"><div className="panel-heading"><div><h2>Your monthly rhythm</h2><p>Income and expenses from your actual transactions</p></div></div>{overview.data?.monthly?.length ? <ResponsiveContainer width="100%" height={340}><AreaChart data={overview.data.monthly}><CartesianGrid stroke="#f0eef5" vertical={false} /><XAxis dataKey="month" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#858292' }} /><YAxis axisLine={false} tickLine={false} tickFormatter={v => `₹${v / 1000}k`} tick={{ fontSize: 11, fill: '#858292' }} /><Tooltip formatter={v => money(Number(v))} /><Area dataKey="income" name="Money in" type="monotone" stroke="#7352B5" fill="#eae2fa" strokeWidth={2} /><Area dataKey="expenses" name="Money out" type="monotone" stroke="#d77895" fill="#f8dce6" strokeWidth={2} /></AreaChart></ResponsiveContainer> : <ChartEmpty text="Your actual financial trends will appear when you add a transaction." />}</section></div>
}

function Tax() {
  return <div className="page-wrap"><PageHeader eyebrow="A LITTLE MORE PEACE OF MIND" title="Tax centre" subtitle="Keep your Indian tax records together, without the guesswork." /><section className="panel tax-notice"><div className="tax-icon"><ShieldCheck size={22} /></div><div><h2>Thoughtful records. No made-up estimates.</h2><p>Tax rates and eligibility depend on the financial year and your situation. We haven’t independently verified the current official rules, so estimates are turned off rather than risk showing misleading numbers. This journal isn’t tax advice.</p><a href="https://www.incometax.gov.in/iec/foportal/" target="_blank" rel="noreferrer">Visit the official Income Tax Department <ArrowUpRight size={14} /></a></div></section><div className="tax-columns"><section className="panel"><div className="panel-heading"><div><h2>Your financial year</h2><p>India’s financial year runs from 1 April to 31 March.</p></div></div><div className="fy-display"><div className="fy-calendar"><CalendarDays size={21} /></div><div><small>FINANCIAL YEAR</small><strong>{indianFY()}</strong><span>Assessment year: {assessmentYear()}</span></div></div></section><section className="panel"><div className="panel-heading"><div><h2>Gather as you go</h2><p>A little tax-ready housekeeping.</p></div></div><ul className="check-list">{['Add your salary and income records', 'Keep Form 16 and tax documents together', 'Record TDS and tax payments', 'Gather eligible deduction proofs'].map((item, i) => <li key={item}><span>{i + 1}</span>{item}<Link to="/documents">Add</Link></li>)}</ul></section></div></div>
}
function indianFY() { const n = referenceDate; return `FY ${n.getMonth() >= 3 ? n.getFullYear() : n.getFullYear() - 1}–${String((n.getMonth() >= 3 ? n.getFullYear() + 1 : n.getFullYear()) + 1).slice(-2)}` }
function assessmentYear() { const n = referenceDate; return `${n.getMonth() >= 3 ? n.getFullYear() + 1 : n.getFullYear()}–${String((n.getMonth() >= 3 ? n.getFullYear() + 2 : n.getFullYear() + 1)).slice(-2)}` }

function Categories({ onAdd }: { onAdd: () => void }) {
  const navigate = useNavigate()
  const query = useResource<Category[]>('categories', '/categories')
  const transactions = useResource<Transaction[]>('transactions', '/transactions')
  const [type, setType] = useState<'EXPENSE' | 'INCOME'>('EXPENSE')
  const categories = query.data?.filter(category => category.type === type) ?? []
  const entries = (transactions.data ?? []).filter(transaction => transaction.type === type)
  const groups = new Map<string, { category?: Category, rows: Transaction[], totalMinor: number }>()
  for (const transaction of entries) {
    const category = categories.find(item => item.name === transaction.categoryName)
    const key = category?.id ?? '__uncategorised__'
    const group = groups.get(key) ?? { category, rows: [], totalMinor: 0 }
    group.rows.push(transaction)
    group.totalMinor += Math.round(transaction.amount * 100)
    groups.set(key, group)
  }
  const orderedGroups = [...groups.values()].sort((first, second) => second.totalMinor - first.totalMinor)
  const total = orderedGroups.reduce((sum, group) => sum + group.totalMinor, 0) / 100
  const busy = query.isLoading || transactions.isLoading
  return <div className="page-wrap">
    <PageHeader eyebrow="A PLACE FOR EVERY LITTLE THING" title="Your categories" subtitle="See how your transactions are grouped, and where your money is going." action={<ActionButton onClick={onAdd}>Add category</ActionButton>} />
    <section className="panel category-page">
      <div className="category-page-header">
        <div><h2>Activity by category</h2><p>Totals are calculated from your saved transactions.</p></div>
        <div className="category-type-switch" role="group" aria-label="Choose transaction type">
          <button type="button" aria-pressed={type === 'EXPENSE'} className={type === 'EXPENSE' ? 'selected' : ''} onClick={() => setType('EXPENSE')}>Expenses</button>
          <button type="button" aria-pressed={type === 'INCOME'} className={type === 'INCOME' ? 'selected' : ''} onClick={() => setType('INCOME')}>Income</button>
        </div>
      </div>
      <div className="category-summary">
        <span>{type === 'EXPENSE' ? 'TOTAL EXPENSES' : 'TOTAL INCOME'}</span>
        <strong>{money(total)}</strong>
        <small>{entries.length} {entries.length === 1 ? 'transaction' : 'transactions'} · all recorded time</small>
      </div>
      {busy ? <TableLoading /> : orderedGroups.length ? <div className="category-groups">
        {orderedGroups.map(({ category, rows, totalMinor }, index) => <article className="category-group" key={category?.id ?? '__uncategorised__'}>
          <div className="category-group-heading">
            <div className="category-group-name"><i style={{ background: category?.color || chartColors[index % chartColors.length] }} /><div><h3>{category?.name ?? 'Uncategorised'}</h3><span>{rows.length} {rows.length === 1 ? 'transaction' : 'transactions'}</span></div></div>
            <strong>{money(totalMinor / 100)}</strong>
          </div>
          <ul>{rows.slice(0, 4).map(transaction => <li key={transaction.id}><span>{transaction.title}<small>{new Date(transaction.occurredAt).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' })}</small></span><strong>{money(transaction.amount)}</strong></li>)}</ul>
          {rows.length > 4 && <Link className="category-more-link" to="/transactions">View all {rows.length} transactions <ChevronRight size={13} /></Link>}
        </article>)}
      </div> : <EmptyState title={type === 'EXPENSE' ? 'No expenses to group yet' : 'No income to group yet'} text={`When you save a ${type.toLowerCase()} transaction with a category, its total will show up here.`} onAction={() => navigate('/transactions')} actionText="Go to transactions" />}
      {!query.isLoading && categories.length > 0 && <div className="category-available"><h3>Your {type.toLowerCase()} categories</h3><div className="category-chips">{categories.map(category => <span className="category-pill category-large" key={category.id}><i style={{ background: category.color || chartColors[category.id.length % chartColors.length] }} />{category.name}</span>)}</div></div>}
    </section>
  </div>
}

function CalendarPage() {
  const transactions = useResource<Transaction[]>('transactions', '/transactions')
  const now = CALENDAR_TODAY
  const [shown, setShown] = useState(() => new Date(now.getFullYear(), now.getMonth(), 1))
  const days = new Date(shown.getFullYear(), shown.getMonth() + 1, 0).getDate()
  const offset = (new Date(shown.getFullYear(), shown.getMonth(), 1).getDay() + 6) % 7
  const currentMonthTransactions = (transactions.data ?? []).filter(t => { const d = new Date(t.occurredAt); return d.getFullYear() === shown.getFullYear() && d.getMonth() === shown.getMonth() })
  return <div className="page-wrap"><PageHeader eyebrow="A LITTLE LOOK AHEAD" title="Financial calendar" subtitle="See the month and all your recorded money moments in one place." /><section className="panel calendar-panel"><div className="panel-heading"><div><h2>{shown.toLocaleString('en-IN', { month: 'long', year: 'numeric' })}</h2><p>Dates with activity from your transactions</p></div><div className="calendar-nav"><button onClick={() => setShown(new Date(shown.getFullYear(), shown.getMonth() - 1, 1))} aria-label="Previous month"><ChevronLeft size={17} /></button><button onClick={() => setShown(new Date(now.getFullYear(), now.getMonth(), 1))}>Today</button><button onClick={() => setShown(new Date(shown.getFullYear(), shown.getMonth() + 1, 1))} aria-label="Next month"><ChevronRight size={17} /></button></div></div><div className="calendar-grid">{['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'].map(d => <div className="calendar-dow" key={d}>{d}</div>)}{Array.from({ length: offset }, (_, i) => <div className="calendar-day calendar-blank" key={`e-${i}`} />)}{Array.from({ length: days }, (_, i) => { const date = i + 1; const entries = currentMonthTransactions.filter(t => new Date(t.occurredAt).getDate() === date); return <div key={date} className={`calendar-day ${date === now.getDate() && shown.getMonth() === now.getMonth() && shown.getFullYear() === now.getFullYear() ? 'calendar-today' : ''}`}><span>{date}</span>{entries.slice(0, 2).map(t => <small className={t.type === 'INCOME' ? 'calendar-income' : 'calendar-expense'} key={t.id}>{money(t.amount)}</small>)}</div> })}</div></section></div>
}

function Documents() {
  const client = useQueryClient()
  const documents = useResource<{ id: string, fileName: string, category: string, financialYear?: string, notes?: string, expiresOn?: string }[]>('documents', '/documents')
  const [file, setFile] = useState<File>()
  const [category, setCategory] = useState('OTHER')
  const [year, setYear] = useState('')
  const [notes, setNotes] = useState('')
  const [expiresOn, setExpiresOn] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function save() {
    if (!file) { setError('Choose a private document to keep in your vault.'); return }
    const form = new FormData()
    form.append('file', file); form.append('category', category)
    if (year) form.append('financialYear', year)
    if (notes) form.append('notes', notes)
    if (expiresOn) form.append('expiresOn', expiresOn)
    setBusy(true); setError('')
    try { await api.post('/documents', form); await client.invalidateQueries({ queryKey: ['documents'] }); setFile(undefined); setNotes('') }
    catch (e: unknown) { setError((e as { response?: { data?: { message?: string } } }).response?.data?.message ?? 'We couldn’t save that document. Check the file and try again.') }
    finally { setBusy(false) }
  }
  async function open(id: string, name: string) {
    try {
      const { data } = await api.get<Blob>(`/documents/${id}/file`, { responseType: 'blob' })
      const link = document.createElement('a'); const url = URL.createObjectURL(data)
      link.href = url; link.download = name; link.click(); window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch { setError('We couldn’t open that document. Please try again.') }
  }
  async function remove(id: string) {
    if (!window.confirm('Delete this document from your vault? This can’t be undone.')) return
    try { await api.delete(`/documents/${id}`); await client.invalidateQueries({ queryKey: ['documents'] }) }
    catch { setError('We couldn’t delete that document. Please try again.') }
  }
  return <div className="page-wrap"><PageHeader eyebrow="IMPORTANT THINGS, KEPT CLOSE" title="Documents" subtitle="A tidy, private place for tax papers and financial proofs." /><section className="panel document-form"><div className="panel-heading"><div><h2>Add a document to your private vault</h2><p>Files are encrypted in transit, validated and only available to your account.</p></div><div className="upload-icon"><FileText size={20} /></div></div><div className="document-fields"><label>Document<input type="file" accept="image/jpeg,image/png,image/webp,application/pdf" onChange={event => { setFile(event.target.files?.[0]); setError('') }} /></label><label>Category<select value={category} onChange={e => setCategory(e.target.value)}>{[['FORM_16', 'Form 16'], ['FORM_26AS', 'Form 26AS'], ['AIS', 'AIS'], ['SALARY_SLIP', 'Salary slip'], ['RENT_RECEIPT', 'Rent receipt'], ['INVESTMENT_PROOF', 'Investment proof'], ['INSURANCE', 'Insurance'], ['DONATION', 'Donation'], ['MEDICAL', 'Medical'], ['LOAN', 'Loan'], ['TAX_CHALLAN', 'Tax challan'], ['OTHER', 'Other']].map(([value, name]) => <option value={value} key={value}>{name}</option>)}</select></label><label>Financial year<input placeholder="2025-26" value={year} onChange={e => setYear(e.target.value)} maxLength={7} /></label><label>Expiry date (optional)<input type="date" value={expiresOn} onChange={e => setExpiresOn(e.target.value)} /></label><label className="document-notes">Notes (optional)<input placeholder="A detail worth remembering" value={notes} onChange={e => setNotes(e.target.value)} maxLength={1000} /></label></div>{error && <div role="alert" className="form-error">{error}</div>}<div className="document-form-footer"><span>PDF, JPEG, PNG or WebP · Up to 10 MB</span><button className="button button-purple" onClick={() => void save()} disabled={busy}>{busy ? 'Saving securely…' : 'Save document'} <ChevronRight size={15} /></button></div></section><div className="receipt-section-heading"><h2>Your private documents</h2><span>{documents.data?.length ?? 0} files</span></div>{documents.isLoading ? <TableLoading /> : documents.data?.length ? <div className="document-list panel">{documents.data.map(doc => <article key={doc.id} className="document-row"><div className="document-file-icon"><FileText size={18} /></div><div className="document-file-info"><strong>{doc.fileName}</strong><span>{doc.category.replaceAll('_', ' ')}{doc.financialYear ? ` · FY ${doc.financialYear}` : ''}{doc.expiresOn ? ` · Expires ${doc.expiresOn}` : ''}</span>{doc.notes && <small>{doc.notes}</small>}</div><button className="button button-outline" onClick={() => void open(doc.id, doc.fileName)}>Open</button><button className="row-delete" onClick={() => void remove(doc.id)} aria-label={`Delete ${doc.fileName}`}><X size={15} /></button></article>)}</div> : <div className="panel notification-empty"><div className="empty-illustration">✳</div><h2>Your private vault is ready.</h2><p>Keep important financial records close and easy to find.</p></div>}</div>
}

function Notifications() {
  const data = useResource<{ id: string, title: string, message: string, createdAt: string, read: boolean }[]>('notifications', '/notifications')
  return <div className="page-wrap"><PageHeader eyebrow="LITTLE THINGS TO REMEMBER" title="Your notifications" subtitle="A kind nudge for the things worth keeping an eye on." />{data.data?.length ? <section className="panel notification-list">{data.data.map(n => <article key={n.id} className="notification-row"><div className="notification-icon"><Bell size={17} /></div><div><strong>{n.title}</strong><p>{n.message}</p><small>{new Date(n.createdAt).toLocaleDateString('en-IN')}</small></div><button onClick={() => void api.patch(`/notifications/${n.id}/read`)}>Mark read</button></article>)}</section> : <section className="panel notification-empty"><div className="empty-illustration">✳</div><h2>All caught up, for now.</h2><p>Helpful reminders will find a home here as your journal grows.</p></section>}</div>
}

function Reports() {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  async function exportCsv() {
    setBusy(true); setError('')
    try {
      const { data } = await api.get<Blob>('/reports/transactions.csv', { responseType: 'blob' })
      const url = URL.createObjectURL(data)
      const link = document.createElement('a'); link.href = url; link.download = 'receipt-journal-transactions.csv'; link.click()
      window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch { setError('We couldn’t create this report. Please try again.') }
    finally { setBusy(false) }
  }
  return <div className="page-wrap"><PageHeader eyebrow="YOUR NUMBERS, YOUR WAY" title="Reports" subtitle="Download an honest export of your real financial activity." /><section className="panel report-card"><div className="report-icon"><FileText size={22} /></div><div><h2>Transaction statement</h2><p>A CSV export of your transactions, with dates, accounts, categories and amounts. Opens in spreadsheet apps.</p><span>Includes your actual saved transactions · INR amounts</span></div><button className="button button-purple" onClick={() => void exportCsv()} disabled={busy}>{busy ? 'Preparing…' : 'Download CSV'} <ArrowDownLeft size={15} /></button></section>{error && <div role="alert" className="form-error report-error">{error}</div>}<div className="security-note"><ShieldCheck size={16} /> Exports are generated for your account only and contain no other users’ records.</div></div>
}

function ResourceEntry({ kind, onClose }: { kind: 'account' | 'budget' | 'goal' | 'category', onClose: () => void }) {
  const categories = useResource<Category[]>('categories', '/categories')
  const client = useQueryClient()
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const titles = { account: 'Bring an account into view', budget: 'Set a kind little guardrail', goal: 'Give a good thing room to grow', category: 'Name a little money moment' }
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = Object.fromEntries(new FormData(event.currentTarget).entries())
    setBusy(true); setError('')
    const payload = kind === 'account' ? {
      name: form.name, type: form.type, currency: 'INR',
      openingBalance: String(form.openingBalance), creditLimit: form.creditLimit ? String(form.creditLimit) : null,
    } : kind === 'budget' ? {
      name: form.name, amount: String(form.amount), period: form.period,
      categoryId: form.categoryId || null, warningThreshold: Number(form.warningThreshold),
    } : kind === 'goal' ? {
      name: form.name, targetAmount: String(form.targetAmount), initialAmount: String(form.initialAmount),
      targetDate: form.targetDate || null, color: '#EAE2FA',
    } : { name: form.name, type: form.type, color: form.color || '#7352B5' }
    try {
      const endpoint = kind === 'category' ? '/categories' : `/${kind === 'goal' ? 'goals' : `${kind}s`}`
      await api.post(endpoint, payload)
      await client.invalidateQueries()
      onClose()
    } catch (e: unknown) {
      setError((e as { response?: { data?: { message?: string } } }).response?.data?.message ?? 'We couldn’t save that just yet. Check your details and try again.')
    } finally { setBusy(false) }
  }
  return <div className="modal-backdrop" onClick={e => e.target === e.currentTarget && onClose()}><section className="quick-modal resource-modal" role="dialog" aria-modal="true" aria-labelledby="resource-title"><div className="modal-heading"><div><div className="page-eyebrow">YOUR JOURNAL, YOUR WAY</div><h2 id="resource-title">{titles[kind]}</h2></div><button className="icon-button" onClick={onClose} aria-label="Close"><X size={19} /></button></div><form onSubmit={event => void submit(event)}><label>{kind === 'account' ? 'What would you like to call it?' : kind === 'budget' ? 'Give your plan a name' : kind === 'goal' ? 'What are you saving for?' : 'Category name'}<input name="name" minLength={2} maxLength={100} placeholder={kind === 'goal' ? 'e.g. A weekend away' : 'A name that makes sense to you'} required /></label>
    {kind === 'account' && <><label>Account type<select name="type" defaultValue="SAVINGS"><option value="SAVINGS">Savings account</option><option value="CURRENT">Current account</option><option value="CASH">Cash wallet</option><option value="CREDIT_CARD">Credit card</option><option value="DIGITAL_WALLET">Digital wallet</option><option value="INVESTMENT">Investment account</option><option value="OTHER">Other</option></select></label><div className="form-two-col"><label>Opening balance (INR)<input name="openingBalance" type="number" step="0.01" defaultValue="0" required /></label><label>Credit limit (INR)<input name="creditLimit" type="number" step="0.01" min="0" placeholder="Optional" /></label></div></>}
    {kind === 'budget' && <><div className="form-two-col"><label>Monthly amount (INR)<input name="amount" type="number" min="0.01" step="0.01" required /></label><label>How often<select name="period" defaultValue="MONTHLY"><option value="MONTHLY">Monthly</option><option value="WEEKLY">Weekly</option></select></label></div><label>Category<select name="categoryId" defaultValue=""><option value="">Overall spending</option>{categories.data?.filter(c => c.type === 'EXPENSE').map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select></label><label>Give me a gentle heads-up at<select name="warningThreshold" defaultValue="80"><option value="70">70% used</option><option value="80">80% used</option><option value="90">90% used</option></select></label></>}
    {kind === 'goal' && <><div className="form-two-col"><label>Target (INR)<input name="targetAmount" type="number" step="0.01" min="0.01" required /></label><label>Already saved (INR)<input name="initialAmount" type="number" step="0.01" min="0" defaultValue="0" required /></label></div><label>Something to look forward to<select name="targetDate" defaultValue=""><option value="">No date in mind</option><option value={GOAL_DATE_OPTIONS[0]}>In three months</option><option value={GOAL_DATE_OPTIONS[1]}>In six months</option><option value={GOAL_DATE_OPTIONS[2]}>In a year</option></select></label></>}
    {kind === 'category' && <><label>What kind of category?<select name="type" defaultValue="EXPENSE"><option value="EXPENSE">Spending</option><option value="INCOME">Income</option></select></label><label>A little colour<input name="color" type="color" defaultValue="#7352B5" /></label></>}
    {error && <div className="form-error" role="alert">{error}</div>}<div className="modal-footer"><span><ShieldCheck size={14} /> Private to your journal</span><button className="button button-purple" disabled={busy}>{busy ? 'Saving…' : 'Save to my journal'} <ChevronRight size={16} /></button></div></form></section></div>
}

function SettingsPage({ dark, setDark }: { dark: boolean, setDark: (value: boolean) => void }) {
  const { signOut } = useAuth()
  return <div className="page-wrap"><PageHeader eyebrow="MAKE THIS SPACE YOURS" title="A few preferences" subtitle="Little choices that help your journal feel like home." /><section className="panel settings-panel"><div className="settings-row"><div><strong>Your preferred currency</strong><span>Amounts in Receipt Journal are currently displayed in Indian Rupees.</span></div><span className="setting-value">₹ INR <span>›</span></span></div><div className="settings-row"><div><strong>Your appearance</strong><span>Choose a softer, brighter, or evening-friendly view.</span></div><button className={`theme-toggle ${dark ? 'toggle-on' : ''}`} aria-label="Toggle dark theme" aria-pressed={dark} onClick={() => setDark(!dark)}><i /></button></div><div className="settings-row"><div><strong>Your personal information</strong><span>Visit your profile to review the details on your account.</span></div><Link to="/profile" className="setting-link">View your profile <ChevronRight size={15} /></Link></div><div className="settings-row"><div><strong>Sign out of your account</strong><span>Private and secure; you can always come back later.</span></div><button className="button button-outline" onClick={() => void signOut()}><LogOut size={15} /> Sign out</button></div></section><p className="settings-reassurance"><ShieldCheck size={15} /> Your account information is private to you.</p></div>
}

function Profile() {
  const { user, updateUser } = useAuth()
  const [message, setMessage] = useState('')
  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    try { const response = await api.patch<User>('/profile', { name: form.get('name') }); updateUser(response.data); setMessage('Your profile has been updated.') }
    catch { setMessage('We couldn’t save those changes just yet.') }
  }
  return <div className="page-wrap"><PageHeader eyebrow="THE PERSON BEHIND THE NUMBERS" title="Your profile" subtitle="A few details about you and your journal." /><section className="panel profile-panel"><form onSubmit={save}><label>Your name<input name="name" defaultValue={user?.name} minLength={2} required /></label><label>Email address<input value={user?.email ?? ''} readOnly /></label><label>Default currency<input value="Indian rupee · INR" readOnly /></label>{message && <div className="form-notice" role="status">{message}</div>}<button className="button button-purple">Save changes <ChevronRight size={16} /></button></form></section></div>
}

function EmptyState({ title, text, actionText, onAction }: { title: string, text: string, actionText?: string, onAction?: () => void }) {
  return <div className="chart-empty full-empty"><div className="empty-illustration">✳</div><strong>{title}</strong><span>{text}</span>{actionText && onAction && <button className="button button-purple" onClick={onAction}><Plus size={15} /> {actionText}</button>}</div>
}

function QuickAdd({ onClose }: { onClose: () => void }) {
  const [kind, setKind] = useState<'EXPENSE' | 'INCOME' | 'TRANSFER' | 'REFUND' | 'INVESTMENT' | 'LOAN_PAYMENT'>('EXPENSE')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(false)
  const accounts = useResource<Account[]>('accounts', '/accounts')
  const categories = useResource<Category[]>('categories', '/categories')
  const create = useAddTransaction()
  const { register, handleSubmit, setValue, watch, formState: { errors } } = useForm<TransactionForm>({ resolver: zodResolver(transactionSchema), defaultValues: { type: kind, occurredAt: LOCAL_DATETIME_NOW } })
  const selectedAccount = watch('accountId')
  const onSubmit = handleSubmit(async values => { setError(''); try { await create.mutateAsync(values); setSuccess(true); window.setTimeout(onClose, 850) } catch (e: unknown) { setError((e as { response?: { data?: { message?: string } } }).response?.data?.message ?? 'Please check the account and amount, then try again.') } })
  return <div className="modal-backdrop" onClick={e => e.target === e.currentTarget && onClose()}><section className="quick-modal" role="dialog" aria-modal="true" aria-labelledby="quick-title"><div className="modal-heading"><div><div className="page-eyebrow">KEEPING TRACK, SIMPLY</div><h2 id="quick-title">Add a money moment</h2></div><button className="icon-button" onClick={onClose} aria-label="Close"><X size={19} /></button></div>{success ? <div className="success-state"><div>✓</div><strong>Safely in your journal.</strong><span>Your account balance has been updated.</span></div> : <><div className="transaction-tabs">{(['EXPENSE', 'INCOME', 'TRANSFER', 'REFUND', 'INVESTMENT', 'LOAN_PAYMENT'] as const).map(type => <button key={type} onClick={() => { setKind(type); setValue('type', type); setValue('categoryId', '') }} className={kind === type ? 'transaction-tab-active' : ''}>{type === 'LOAN_PAYMENT' ? 'Loan payment' : type[0] + type.slice(1).toLowerCase()}</button>)}</div><form onSubmit={onSubmit}><input type="hidden" {...register('type')} /><label>What was it for?<input placeholder="A little something..." {...register('title')} />{errors.title && <small className="field-error">{errors.title.message}</small>}</label><div className="form-two-col"><label>Amount in INR<input type="number" step="0.01" min="0.01" placeholder="0.00" {...register('amount')} />{errors.amount && <small className="field-error">{errors.amount.message}</small>}</label><label>Date<input type="datetime-local" {...register('occurredAt')} /></label></div><div className="form-two-col"><label>Account<select defaultValue="" {...register('accountId')}><option value="" disabled>Choose an account</option>{accounts.data?.map(a => <option key={a.id} value={a.id}>{a.name}</option>)}</select>{errors.accountId && <small className="field-error">{errors.accountId.message}</small>}</label><label>Category<select defaultValue="" {...register('categoryId')}><option value="">No category yet</option>{categories.data?.filter(c => kind === 'INCOME' ? c.type === 'INCOME' : c.type === 'EXPENSE').map(c => <option key={c.id} value={c.id}>{c.name}</option>)}</select></label></div>{kind === 'TRANSFER' && <label>Move to<select defaultValue="" {...register('destinationAccountId')}><option value="" disabled>Choose a destination</option>{accounts.data?.filter(a => a.id !== selectedAccount).map(a => <option key={a.id} value={a.id}>{a.name}</option>)}</select></label>}{error && <div className="form-error" role="alert">{error}</div>}<div className="modal-footer"><span><ShieldCheck size={14} /> Private to your journal</span><button disabled={create.isPending} className="button button-purple" type="submit">{create.isPending ? 'Saving…' : 'Add to my journal'} <ChevronRight size={16} /></button></div></form></>}</section></div>
}

function NotFound() { return <div className="not-found"><span className="not-found-404">404</span><h1>A little off the map.</h1><p>That page isn’t in your journal just yet.</p><Link to="/dashboard" className="button button-purple"><ChevronLeft size={16} /> Back to your dashboard</Link></div> }

export default App
