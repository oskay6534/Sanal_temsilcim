import React, { useState } from 'react'
import { Link } from 'react-router-dom'
import { CalendarDays, Clock, BookOpen, MapPin } from 'lucide-react'
import { usePortal } from '../context/Portal'
import { academic, request } from '../services/api'
import { useData } from '../hooks/useData'
import { Button, Query, Load, Tag, DataTable, Section, format, Empty, date } from '../components/Common'
import { field, reference, choice } from '../components/Form'

const days = ['Pazartesi', 'Sali', 'Carsamba', 'Persembe', 'Cuma', 'Cumartesi', 'Pazar']
const room = (id) =>
  reference(
    'derslikId',
    'Derslik',
    academic + 'classrooms',
    'derslik_id',
    (r) => r.bina_adi + ' / ' + r.oda_kodu,
    id,
  )
const sessionFields = [
  room(),
  field('baslangic', 'Başlangıç', 'datetime-local'),
  field('bitis', 'Bitiş', 'datetime-local'),
]
const scheduleFields = (row) => [
  room(row?.derslik_id),
  choice('gun', 'Gün', days, row?.gun),
  field('baslangic', 'Başlangıç', 'time', row?.baslangic_saati),
  field('bitis', 'Bitiş', 'time', row?.bitis_saati),
]
export const person = (row) => row.ad + ' ' + row.soyad + ' (#' + row.kullanici_id + ')'
export const studentPicker = (url, label = 'Öğrenci') =>
  reference(
    'ogrenciId',
    label,
    url,
    'ogrenci_id',
    (r) => r.ad + ' ' + r.soyad + ' (#' + r.ogrenci_id + ')',
  )

export function Offerings({ courses }) {
  const { teacher, admin, edit, go, user, version } = usePortal()
  const catalog = useData(academic + 'courses', version)
  const instructors = useData(admin ? academic + 'instructors' : null, version)
  const semesters = useData(academic + 'semesters', version)
  const [search, set] = useState('')
  function addCourse() {
    edit('Ders ekle', academic + 'courses', [
      reference('bolumId', 'Bölüm', academic + 'departments', 'bolum_id', (row) => row.ad),
      field('kod', 'Ders kodu'),
      field('ad', 'Ders adı'),
      field('kredi', 'Kredi', 'number'),
      field('akts', 'AKTS', 'number'),
    ])
  }

  function instructorField(value) {
    const teachers = instructors.data || []
    const options = teachers.map((row) => row.kullanici_id)
    const describe = (id) => {
      const teacher = teachers.find((row) => row.kullanici_id === id)
      return teacher.ad + ' ' + teacher.soyad + ' (#' + id + ')'
    }
    return { ...choice('akademisyenId', 'Akademisyen', options, value), describe, numeric: true }
  }

  function create() {
    const fields = [
      reference(
        'dersId',
        'Ders',
        academic + 'courses',
        'ders_id',
        (r) => r.ders_kodu + ' · ' + r.ders_adi,
      ),
      reference(
        'donemId',
        'Dönem',
        academic + 'semesters',
        'donem_id',
        (r) => r.yil + ' ' + format(r.donem_tipi),
        semesters.data?.find((r) => r.aktif_mi)?.donem_id,
      ),
      field('sube', 'Şube kodu'),
      field('kontenjan', 'Kontenjan', 'number'),
      reference('sinifId', 'Sınıf', academic + 'classes', 'sinif_id', (r) => r.ad, undefined, false),
    ]
    if (admin) fields.push(instructorField())
    edit('Şube aç', academic + 'offerings', fields)
  }
  return (
    <>
      <div className="toolbar">
        <input
          className="form-control"
          aria-label="Derslerde ara"
          placeholder="Ders kodu veya adıyla ara"
          value={search}
          onChange={(e) => set(e.target.value)}
        />
        {admin && <Button onClick={addCourse}>Ders ekle</Button>}
        {(teacher || admin) && (
          <Button primary onClick={create} disabled={admin && (!catalog.data?.length || !instructors.data?.length)}>
            Şube aç
          </Button>
        )}
      </div>
      {admin && (
        <Load state={catalog}>
          {(items) => (
            <p className="text-muted">
              {items.length ? 'Dersi programa eklemek için aktif dönemde şube açın.' : 'Önce Ders ekle ile kataloğa bir ders kaydedin.'}
              {' '}<Link to="/courses">Ders kataloğunu aç</Link>
            </p>
          )}
        </Load>
      )}
      {admin && <Load state={instructors}>{(items) => items.length === 0 ? <Empty>Şube açmak için önce aktif bir akademisyen ekleyin.</Empty> : null}</Load>}
      <Load state={courses}>
        {(items) => (
          <div className="cards">
            {items
              .filter((r) =>
                (r.ders_kodu + ' ' + r.ders_adi)
                  .toLocaleLowerCase('tr')
                  .includes(search.toLocaleLowerCase('tr')),
              )
              .map((row, i) => {
                const semester = semesters.data?.find((d) => d.donem_id === row.donem_id)
                const active = row.aktif_mi
                const id = row.acilan_ders_id
                return (
                  <article key={id} className="panel">
                    <div className="d-flex align-items-center justify-content-between">
                      <span className={'tile tone' + (i % 4)}>
                        <BookOpen />
                      </span>
                      <Tag>{active}</Tag>
                    </div>
                    <h3 className="mt-3">{row.ders_adi}</h3>
                    <p>
                      {row.ders_kodu} · Şube {row.sube_kodu}
                    </p>
                    <small>
                      {semester
                        ? semester.yil + ' ' + format(semester.donem_tipi)
                        : 'Dönem ' + row.donem_id}{' '}
                      · Kontenjan {row.kontenjan}
                    </small>
                    <div className="actions mt-3">
                      <Button primary={false} onClick={() => go(row)}>
                        Program ve oturumlar
                      </Button>
                      <Button onClick={() => go(row, 'duyurular')}>Duyurular</Button>
                      {(admin || (teacher && user.kullanici_id === row.akademisyen_id)) && (
                        <Button
                          onClick={() =>
                            edit(
                              'Şubeyi düzenle',
                              academic + 'offerings/' + id,
                              [
                                admin ? instructorField(row.akademisyen_id) : field('akademisyenId', 'Akademisyen ID', 'number', row.akademisyen_id),
                                field('kontenjan', 'Kontenjan', 'number', row.kontenjan),
                                field('aktif', 'Şube aktif', 'checkbox', active),
                              ],
                              'put',
                            )
                          }
                        >
                          Düzenle
                        </Button>
                      )}
                    </div>
                  </article>
                )
              })}
          </div>
        )}
      </Load>
    </>
  )
}
export function Schedule({ courses }) {
  const { course, rows, courseId, choose, admin, version, manage, base, edit, open } = usePortal()
  const [period, filter] = useState('')
  const semesters = useData(academic + 'semesters', version)
  const rooms = useData(academic + 'classrooms', version)
  const slots = useData(
    admin && courseId ? base + '/schedule' : admin ? null : academic + 'me/schedule',
    version,
  )
  const active = period || semesters.data?.find((r) => r.aktif_mi)?.donem_id || ''
  const list = (slots.data || []).filter((row) => admin || !active || row.donem_id === Number(active))
  const [tab, set] = useState('Oturumlar')
  const tabs = ['Oturumlar', 'Haftalık saatler', 'Grup üyeleri']
  if (manage) tabs.push('Ders kayıtları')
  if (!course) return <Load state={courses}>{() => <Empty />}</Load>
  const shown = days.filter((day, i) => i < 5 || list.some((r) => r.gun === day))
  return (
    <>
      <Section
        title="Haftalık takvim"
        action={
          !admin && (
            <select
              aria-label="Dönem"
              className="form-select w-auto"
              value={active}
              onChange={(e) => filter(e.target.value)}
            >
              {semesters.data?.map((s) => (
                <option key={s.donem_id} value={s.donem_id}>
                  {s.yil} {format(s.donem_tipi)}
                </option>
              ))}
            </select>
          )
        }
      >
        {admin ? (
          <p>
            {course.ders_adi} · Şube {course.sube_kodu}
          </p>
        ) : null}
        {slots.error || !slots.data ? (
          <Load state={slots} />
        ) : (
          <div className="week" style={{ '--days': shown.length }}>
            {shown.map((day) => (
              <div key={day}>
                <strong>{format(day)}</strong>
                {list
                  .filter((item) => item.gun === day)
                  .sort((a, b) => a.baslangic_saati.localeCompare(b.baslangic_saati))
                  .map((item) => {
                    const row = rows.find((c) => c.acilan_ders_id === item.acilan_ders_id)
                    const room = rooms.data?.find((c) => c.derslik_id === item.derslik_id)
                    return (
                      <button
                        className={'slot tone' + (rows.indexOf(row) % 4)}
                        key={item.program_id}
                        disabled={!row}
                        onClick={() => choose(item.acilan_ders_id)}
                      >
                        <b>
                          {item.baslangic_saati.slice(0, 5)} – {item.bitis_saati.slice(0, 5)}
                        </b>
                        {row?.ders_adi || 'Ders ' + item.acilan_ders_id}
                        <span>
                          {room ? room.bina_adi + ' ' + room.oda_kodu : 'Derslik ' + item.derslik_id}
                        </span>
                      </button>
                    )
                  })}
              </div>
            ))}
          </div>
        )}
        {slots.data && !list.length && <Empty>Bu dönem için program kaydı yok.</Empty>}
      </Section>
      <section className="panel">
        <div className="heading">
          <h2>Ders ayrıntıları</h2>
          <select
            aria-label="Şube"
            className="form-select course-select"
            value={courseId}
            onChange={(e) => choose(e.target.value)}
          >
            {rows.map((row) => (
              <option key={row.acilan_ders_id} value={row.acilan_ders_id}>
                {row.ders_adi} / {row.sube_kodu} · Dönem {row.donem_id}
              </option>
            ))}
          </select>
        </div>
        <div className="pills">
          {tabs.map((t) => (
            <button key={t} className={t === tab ? 'selected' : ''} onClick={() => set(t)}>
              {t}
            </button>
          ))}
        </div>
        <CourseTools key={courseId + tab} tab={tabs.includes(tab) ? tab : tabs[0]} />
      </section>
    </>
  )
}

export function CourseTools({ tab }) {
  const { manage, base, edit, open, course } = usePortal()
  const students = base + '/students'
  const times = base + '/schedule'
  const sessions = base + '/sessions'
  function history(title, url) {
    open({ title, content: <Query url={url} />, submit: async () => {}, button: 'Tamam' })
  }
  function change(row, status) {
    const fields = [field('neden', 'Değişiklik nedeni', 'textarea', '', false)]
    if (status === 'ERTELENDI') fields.push(...sessionFields)
    edit(format(status), sessions + '/' + row.oturum_id, fields, 'patch', ({ neden, ...session }) => ({
      durum: status,
      neden,
      yeniOturum: status === 'ERTELENDI' ? session : null,
    }))
  }
  if (tab === 'Ders kayıtları')
    return (
      <>
        <Button
          primary
          onClick={() =>
            edit(
              'Öğrenci ekle',
              (v) => students + '/' + v.id,
              [field('id', 'Öğrenci kullanıcı ID', 'number')],
              'put',
              () => null,
            )
          }
        >
          Öğrenci ekle
        </Button>
        <Query
          url={students}
          actions={(row) => (
            <>
              <Button
                onClick={() => history('Kayıt geçmişi', students + '/' + row.ogrenci_id + '/history')}
              >
                Geçmiş
              </Button>
              <Button
                danger
                onClick={() =>
                  edit(
                    row.ad + ' ' + row.soyad + ' dersten çıkarılsın mı?',
                    students + '/' + row.ogrenci_id,
                    [],
                    'delete',
                  )
                }
              >
                Çıkar
              </Button>
            </>
          )}
        />
      </>
    )
  if (tab === 'Grup üyeleri') return <Query url={academic + 'groups/' + course.grup_id + '/members'} />
  if (tab === 'Haftalık saatler')
    return (
      <>
        {manage && (
          <Button primary onClick={() => edit('Programa ekle', times, scheduleFields())}>
            Saat ekle
          </Button>
        )}
        <Query
          url={times}
          actions={
            manage
              ? (r) => (
                  <>
                    <Button
                      onClick={() =>
                        edit('Saati düzenle', times + '/' + r.program_id, scheduleFields(r), 'put')
                      }
                    >
                      Düzenle
                    </Button>
                    <Button
                      danger
                      onClick={() =>
                        edit('Program saati silinsin mi?', times + '/' + r.program_id, [], 'delete')
                      }
                    >
                      Sil
                    </Button>
                  </>
                )
              : null
          }
        />
      </>
    )
  return (
    <>
      {manage && (
        <Button primary onClick={() => edit('Ders oturumu oluştur', sessions, sessionFields)}>
          Oturum oluştur
        </Button>
      )}
      <Query url={sessions}>
        {(rows) =>
          [...rows].reverse().map((row) => (
            <div className={'feed ' + row.durum} key={row.oturum_id}>
              <Tag>{row.durum}</Tag>
              <h3>
                {date(row.baslangic)} – {date(row.bitis)}
              </h3>
              <p>
                Derslik {row.derslik_id} · {row.neden}
              </p>
              <div className="actions">
                <Button
                  onClick={() => history('Oturum geçmişi', sessions + '/' + row.oturum_id + '/history')}
                >
                  Geçmiş
                </Button>
                {manage &&
                  !['IPTAL_EDILDI', 'TAMAMLANDI'].includes(row.durum) &&
                  ['YAPILACAK', 'ERTELENDI', 'IPTAL_EDILDI', 'TAMAMLANDI']
                    .filter((x) => x !== row.durum || x === 'ERTELENDI')
                    .map((status) => (
                      <Button key={status} onClick={() => change(row, status)}>
                        {
                          {
                            YAPILACAK: 'Onayla',
                            ERTELENDI: 'Ertele',
                            IPTAL_EDILDI: 'İptal et',
                            TAMAMLANDI: 'Tamamla',
                          }[status]
                        }
                      </Button>
                    ))}
              </div>
            </div>
          ))
        }
      </Query>
    </>
  )
}
