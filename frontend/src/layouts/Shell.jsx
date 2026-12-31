import React, { useCallback, useState, useEffect } from 'react'
import { NavLink, Link, Routes, Route, Navigate, useLocation, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard,
  Library,
  CalendarDays,
  Megaphone,
  MessagesSquare,
  Files,
  ChartNoAxesColumn,
  Users,
  Inbox,
  Bell,
  UserRound,
  LogOut,
  Menu,
  X,
  ChevronDown,
  Building2,
  ChartPie,
  School,
  BookOpen,
  CalendarRange,
  DoorOpen,
  Landmark,
  GraduationCap,
  UserCheck,
  CheckCircle,
  RefreshCw,
} from 'lucide-react'
import { Portal } from '../context/Portal'
import { academic, request, endSession } from '../services/api'
import { useData } from '../hooks/useData'
import { useNotifications } from '../hooks/useNotifications'
import { Brand, Load, Button, Empty, Dialog, format } from '../components/Common'
import { EditDialog, editAction } from '../components/Form'
import Overview from '../pages/Overview'
import { Schedule, Offerings, CourseTools } from '../pages/Academic'
import { Catalog, UsersPage, Reports, Profile, Notifications } from '../pages/Management'
import Communication from '../pages/Communication'
import Interaction from '../pages/Interaction'

const common = [
  ['duyurular', 'Duyurular', Megaphone],
  ['sorular', 'Soru ve cevaplar', MessagesSquare],
  ['belgeler', 'Ders belgeleri', Files],
  ['anketler', 'Anketler', ChartNoAxesColumn],
  ['ekipler', 'Proje ekipleri', Users],
  ['talepler', 'Talepler', Inbox],
]
const management = [
  ['kullanicilar', 'Kullanıcılar', Users],
  ['faculties', 'Fakülteler', Landmark],
  ['departments', 'Bölümler', Building2],
  ['classes', 'Sınıflar', School],
  ['classrooms', 'Derslikler', DoorOpen],
  ['semesters', 'Dönemler', CalendarRange],
  ['courses', 'Ders kataloğu', BookOpen],
  ['raporlar', 'Raporlar', ChartPie],
]
const personal = [
  ['bildirimler', 'Bildirimler', Bell],
  ['profil', 'Profilim', UserRound],
]

function renderManagementPage(slug, label) {
  if (slug === 'raporlar') return <Reports />
  if (slug === 'kullanicilar') return <UsersPage />
  return <Catalog key={slug} slug={slug} title={label} />
}

export default function Shell({ user, profile }) {
  const [version, bump] = useState(0)
  const refresh = useCallback(() => bump((v) => v + 1), [])
  const [modal, open] = useState(null)
  const [toast, notify] = useState('')
  const [drawer, menu] = useState(false)
  const [dropdown, toggle] = useState(false)
  const nav = useNavigate()
  const path = useLocation().pathname.slice(1)
  const admin = user.roller.includes('ADMIN')
  const teacher = user.roller.includes('AKADEMISYEN')
  const student = user.roller.includes('OGRENCI')
  const role = admin ? 'ADMIN' : teacher ? 'AKADEMISYEN' : 'OGRENCI'
  const count = useNotifications(version, refresh)
  const courses = useData(academic + (admin ? 'offerings' : 'me/offerings'), version)
  const [id, select] = useState(sessionStorage.getItem('course-' + user.kullanici_id))
  const rows = courses.data || []
  const course =
    rows.find((c) => c.acilan_ders_id === Number(id)) || rows.find((c) => c.aktif_mi) || rows[0]
  function choose(courseId) {
    select(courseId)
    sessionStorage.setItem('course-' + user.kullanici_id, courseId)
  }
  function go(row, page = 'program') {
    choose(row.acilan_ders_id)
    nav('/' + page)
  }
  const main = [
    ['', 'Genel bakış', LayoutDashboard],
    ['dersler', admin ? 'Ders ve şubeler' : 'Derslerim', Library],
    ['program', 'Ders programı', CalendarDays],
  ]
  if (teacher) main.push(['classes', 'Danışmanı olduğum sınıflar', School])
  const links = [...main, ...common, ...(admin ? management : []), ...personal]
  const current = links.find(([slug]) => slug === path)
  useEffect(() => {
    menu(false)
    toggle(false)
    open(null)
    window.scrollTo(0, 0)
  }, [path])
  useEffect(() => {
    const timer = setTimeout(() => notify(''), 3500)
    return () => clearTimeout(timer)
  }, [toast])
  async function logout() {
    try {
      await request('/auth/logout', 'post')
      endSession()
      nav('/giris')
    } catch (err) {
      notify(err.message)
    }
  }
  function section(items) {
    return items.map(([slug, title, Icon]) => (
      <NavLink key={slug} end to={'/' + slug}>
        <Icon size={19} />
        {title}
      </NavLink>
    ))
  }
  const key = course?.acilan_ders_id
  const reps = useData(
    student && key ? academic + 'offerings/' + key + '/representatives' : null,
    version,
  )
  const representative = reps.data?.some((r) => r.ogrenci_id === user.kullanici_id && r.talep_yetkisi)
  const manage = admin || (teacher && course?.akademisyen_id === user.kullanici_id)
  const ctx = {
    user,
    role,
    student,
    admin,
    teacher,
    course,
    rows,
    manage,
    review: manage || representative,
    choose,
    go,
    refresh,
    version,
    open,
    notify,
    edit: editAction(open),
    profile,
    logout,
    count,
    base: academic + 'offerings/' + key,
    courseId: key,
  }
  return (
    <Portal.Provider value={ctx}>
      <div className="shell">
        {drawer && <div className="shade" onClick={() => menu(false)} />}
        <aside className={drawer ? 'visible-nav' : ''}>
          <div className="d-flex align-items-center justify-content-between">
            <Brand />
            <button className="icon d-lg-none" onClick={() => menu(false)} aria-label="Kapat">
              <X />
            </button>
          </div>
          <nav>
            {section(main)}
            <h6>Ders alanı</h6>
            {section(common)}
            {admin && (
              <>
                <h6>Yönetim</h6>
                {section(management)}
              </>
            )}
            <h6>Hesabım</h6>
            {section(personal)}
          </nav>
          <button className="exit" onClick={logout}>
            <LogOut size={18} />
            Çıkış yap
          </button>
        </aside>
        <div className="workspace">
          <header>
            <button className="icon d-lg-none" aria-label="Menü" onClick={() => menu(true)}>
              <Menu />
            </button>
            <span className="me-auto">{current?.[1]}</span>
            <button className="icon" aria-label="Yenile" onClick={refresh}>
              <RefreshCw size={18} />
            </button>
            <Link to="/bildirimler" aria-label="Bildirimler" className="icon bell">
              <Bell size={21} />
              {count > 0 && <b>{count}</b>}
            </Link>
            <button className="identity" aria-expanded={dropdown} onClick={() => toggle(!dropdown)}>
              <b>
                {user.ad[0]}
                {user.soyad[0]}
              </b>
              <span>
                {user.ad} {user.soyad}
                <small>{format(role)}</small>
              </span>
              <ChevronDown size={16} />
            </button>
            {dropdown && (
              <>
                <div className="veil" onClick={() => toggle(false)} />
                <div className="account-menu">
                  <Link to="/profil" onClick={() => toggle(false)}>
                    Profilim
                  </Link>
                  <button onClick={logout}>Çıkış yap</button>
                </div>
              </>
            )}
          </header>
          <main className="surface">
            {path && (
              <div className="heading">
                <h1>{current?.[1]}</h1>
                {common.some(([slug]) => slug === path) && course && (
                  <select
                    aria-label="Ders seç"
                    className="form-select course-select"
                    value={key}
                    onChange={(e) => choose(e.target.value)}
                  >
                    {rows.map((c) => (
                      <option value={c.acilan_ders_id} key={c.acilan_ders_id}>
                        {c.ders_kodu} · {c.ders_adi} / {c.sube_kodu} • Dönem {c.donem_id}
                      </option>
                    ))}
                  </select>
                )}
              </div>
            )}
            <Routes>
              <Route path="/" element={<Overview courses={courses} />} />
              <Route path="/profil" element={<Profile />} />
              <Route path="/bildirimler" element={<Notifications />} />
              <Route path="/dersler" element={<Offerings courses={courses} />} />
              <Route path="/program" element={<Schedule courses={courses} />} />
              {common.map(([slug], i) => (
                <Route
                  key={slug}
                  path={'/' + slug}
                  element={
                    <Load state={courses}>
                      {() =>
                        course ? (
                          <React.Fragment key={slug + key}>
                            {i < 3 ? <Communication page={slug} /> : <Interaction page={slug} />}
                          </React.Fragment>
                        ) : (
                          <Empty>Ders kaydı bulunamadı.</Empty>
                        )
                      }
                    </Load>
                  }
                />
              ))}
              {(admin ? management : teacher ? [main.at(-1)] : []).map(([slug, label]) => (
                <Route
                  key={slug}
                  path={'/' + slug}
                  element={
                    renderManagementPage(slug, label)}
                />
              ))}
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      </div>
      {modal && <EditDialog spec={modal} close={() => open(null)} />}
      {toast && (
        <div className="feedback" role="status">
          <CheckCircle size={19} />
          {toast}
        </div>
      )}
    </Portal.Provider>
  )
}
