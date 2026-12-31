import React, { useState } from 'react'
import { Bell, CheckCheck, UserRound, Lock, Settings } from 'lucide-react'
import { academic, request, endSession } from '../services/api'
import { usePortal } from '../context/Portal'
import { useData } from '../hooks/useData'
import { Section, Button, DataTable, Query, Load, format, date, pretty, Tag } from '../components/Common'
import { field, choice, reference } from '../components/Form'
import { credentials, studentFields, instructorFields } from './Login'
import { person } from './Academic'

const name = field('ad', 'Ad')
const number = (key, label, required = true) => field(key, label, 'number', '', required)
const dept = reference('bolumId', 'Bölüm', academic + 'departments', 'bolum_id', (row) => row.ad)
const catalogs = {
  faculties: ['fakulte_id', [name]],
  departments: [
    'bolum_id',
    [
      reference('fakulteId', 'Fakülte', academic + 'faculties', 'fakulte_id', (r) => r.ad),
      name,
      field('kod', 'Bölüm kodu'),
    ],
    { kod: 'bolum_kodu' },
  ],
  classes: [
    'sinif_id',
    [dept, name, number('duzey', 'Sınıf düzeyi'), number('danismanId', 'Danışman kullanıcı ID', false)],
  ],
  classrooms: [
    'derslik_id',
    [field('bina', 'Bina'), field('oda', 'Oda kodu'), number('kapasite', 'Kapasite')],
    { bina: 'bina_adi', oda: 'oda_kodu' },
  ],
  semesters: ['donem_id', [number('yil', 'Yıl'), choice('tip', 'Dönem', ['Guz', 'Bahar', 'Yaz'])]],
  courses: [
    'ders_id',
    [
      dept,
      field('kod', 'Ders kodu'),
      field('ad', 'Ders adı'),
      number('kredi', 'Kredi'),
      number('akts', 'AKTS'),
    ],
    { kod: 'ders_kodu', ad: 'ders_adi' },
  ],
}
function ClassStudents({ url, admin }) {
  const { edit } = usePortal()
  return (
    <>
      {admin && (
        <Button
          primary
          onClick={() =>
            edit(
              'Sınıfa öğrenci ekle',
              (v) => url + '/' + v.id,
              [number('id', 'Öğrenci kullanıcı ID')],
              'put',
              () => null,
            )
          }
        >
          Öğrenci ekle
        </Button>
      )}
      <Query
        url={url}
        actions={
          admin
            ? (r) => (
                <Button
                  danger
                  onClick={() =>
                    edit('Öğrenci sınıftan çıkarılsın mı?', url + '/' + r.kullanici_id, [], 'delete')
                  }
                >
                  Çıkar
                </Button>
              )
            : null
        }
      />
    </>
  )
}
export function Catalog({ slug, title }) {
  const { admin, user, edit, open } = usePortal()
  const url = academic + slug
  const [id, fields, aliases = {}] = catalogs[slug]
  function save(row) {
    const specs = fields.map((f) => {
      const column = aliases[f.name] || f.name.replace(/[A-Z]/g, (c) => '_' + c.toLowerCase())
      return { ...f, value: row?.[column] ?? '' }
    })
    edit(
      row ? 'Kaydı düzenle' : 'Yeni kayıt',
      row ? url + '/' + row[id] : url,
      specs,
      row ? 'put' : 'post',
    )
  }
  function actions(row) {
    const path = url + '/' + row[id]
    function show(label, suffix) {
      open({
        title: label,
        content: <Query url={path + '/' + suffix} />,
        button: 'Tamam',
        submit: async () => {},
      })
    }
    return (
      <>
        {admin && slug !== 'semesters' && <Button onClick={() => save(row)}>Düzenle</Button>}
        {slug === 'semesters' && !row.aktif_mi && (
          <Button onClick={() => edit('Bu dönem etkinleştirilsin mi?', path + '/active', [], 'put')}>
            Etkinleştir
          </Button>
        )}
        {slug === 'departments' && (
          <>
            <Button onClick={() => show('Öğrenciler', 'students')}>Öğrenciler</Button>
            <Button onClick={() => show('Akademisyenler', 'instructors')}>Akademisyenler</Button>
          </>
        )}
        {slug === 'classes' && (
          <>
            <Button
              onClick={() =>
                open({
                  title: row.ad,
                  content: <ClassStudents url={path + '/students'} admin={admin} />,
                  submit: async () => {},
                  button: 'Tamam',
                })
              }
            >
              Öğrenciler
            </Button>
            <Button onClick={() => show('Dersler', 'offerings')}>Dersler</Button>
            <Button onClick={() => show('Sınıf programı', 'schedule')}>Program</Button>
          </>
        )}
      </>
    )
  }
  return (
    <Section
      title={title}
      action={
        admin && (
          <Button primary onClick={() => save()}>
            {slug === 'courses' ? 'Ders ekle' : 'Yeni kayıt'}
          </Button>
        )
      }
    >
      <Query url={url}>
        {(all) => (
          <DataTable
            rows={admin ? all : all.filter((c) => c.danisman_id === user.kullanici_id)}
            actions={actions}
          />
        )}
      </Query>
    </Section>
  )
}
const roles = ['OGRENCI', 'AKADEMISYEN', 'ADMIN']
function profileFields(role) {
  if (role === 'ADMIN') return []
  return [dept, ...(role === 'OGRENCI' ? studentFields : instructorFields).slice(1)]
}
export function UsersPage() {
  const { open, edit, user } = usePortal()
  const [role, set] = useState('OGRENCI')
  const [filter, filterBy] = useState('')
  function create() {
    edit(format(role) + ' oluştur', academic + 'users?rol=' + role, [
      ...credentials,
      ...profileFields(role),
    ])
  }
  function change(id) {
    const fields = profileFields(role).map((f) => ({ ...f, required: false }))
    open({
      title: 'Yeni rol • ' + format(role),
      content: (
        <p>
          Mevcut profil kullanılacaksa alanları boş bırakın. İlk kez bu role geçen kullanıcı için profil
          bilgilerini girin. Rol değişince açık oturumlar kapanır.
        </p>
      ),
      fields,
      submit: (values) =>
        request(academic + 'users/' + id + '/role', 'put', {
          rol: role,
          profil: Object.values(values).some((v) => v != null) ? values : null,
        }),
    })
  }
  return (
    <Section title="Kullanıcı yönetimi">
      <div className="toolbar">
        <select
          aria-label="Durum"
          className="form-select w-auto"
          value={filter}
          onChange={(e) => filterBy(e.target.value)}
        >
          <option value="">Tüm hesaplar</option>
          <option value="true">Aktif</option>
          <option value="false">Pasif</option>
        </select>
        <div className="actions">
          <label>Hedef rol</label>
          <select
            aria-label="Hedef rol"
            className="form-select w-auto"
            value={role}
            onChange={(e) => set(e.target.value)}
          >
            {roles.map((r) => (
              <option key={r} value={r}>
                {format(r)}
              </option>
            ))}
          </select>
          <Button primary onClick={create}>
            Kullanıcı oluştur
          </Button>
        </div>
      </div>
      <Query url={academic + 'reports/users'}>
        {(rows) => (
          <DataTable
            rows={rows.filter((row) => !filter || String(row.aktif_mi) === filter)}
            actions={(r) => {
              const url = academic + 'users/' + r.kullanici_id
              return (
                <>
                  <Button
                    onClick={() =>
                      open({
                        title: person(r),
                        content: <Query url={url}>{(profile) => <ProfileInfo info={profile} />}</Query>,
                        submit: async () => {},
                        button: 'Tamam',
                      })
                    }
                  >
                    Profil
                  </Button>
                  {r.kullanici_id !== user.kullanici_id && (
                    <>
                      <Button onClick={() => change(r.kullanici_id)}>Rolü değiştir</Button>
                      <Button
                        danger={r.aktif_mi}
                        onClick={() =>
                          edit(
                            person(r) +
                              ' ' +
                              (r.aktif_mi ? 'pasifleştirilsin mi?' : 'etkinleştirilsin mi?'),
                            url + '/activation?aktif=' + !r.aktif_mi,
                            [],
                            'patch',
                          )
                        }
                      >
                        {r.aktif_mi ? 'Pasifleştir' : 'Etkinleştir'}
                      </Button>
                    </>
                  )}
                </>
              )
            }}
          />
        )}
      </Query>
    </Section>
  )
}
export function Reports() {
  const [tab, set] = useState('Genel')
  const paths = { Genel: '', Kontenjan: '/capacity', Girişler: '/logins', 'Denetim kayıtları': '/audit' }
  return (
    <section className="panel">
      <div className="pills">
        {Object.keys(paths).map((k) => (
          <button key={k} className={k === tab ? 'selected' : ''} onClick={() => set(k)}>
            {k}
          </button>
        ))}
      </div>
      <Query key={tab} url={academic + 'reports' + paths[tab]}>
        {(data) => {
          if (!Array.isArray(data)) return <ReportSummary stats={data} />
          return <DataTable rows={data} />
        }}
      </Query>
    </section>
  )
}
function ProfileInfo({ info }) {
  const labels = {
    kullanici_id: 'Kullanıcı no.',
    okul_no_veya_sicil: 'Okul no. / sicil',
    kurumsal_eposta: 'E-posta',
    roller: 'Rol',
    bolum_id: 'Bölüm no.',
    sinif_duzeyi: 'Sınıf',
    giris_yili: 'Giriş yılı',
    danisman_id: 'Danışman no.',
    unvan: 'Unvan',
    ofis_no: 'Ofis',
    aktif_mi: 'Hesap',
  }
  return (
    <dl className="row mt-3">
      {Object.entries(labels)
        .filter(([k]) => info[k] != null)
        .map(([k, label]) => (
          <React.Fragment key={k}>
            <dt className="col-5 py-2 text-secondary">{label}</dt>
            <dd className="col-7 py-2 m-0 text-break">
              {k === 'roller' ? info.roller.map(format).join(', ') : format(info[k])}
            </dd>
          </React.Fragment>
        ))}
    </dl>
  )
}
export function Profile() {
  const { user, role, edit, teacher, profile } = usePortal()
  const url = academic + 'me'
  return (
    <div className="duo">
      <Section title={user.ad + ' ' + user.soyad} action={<Tag>{role}</Tag>}>
        <ProfileInfo info={user} />
        <div className="actions">
          <Button
            onClick={() =>
              edit(
                'Ad ve soyad',
                url,
                [field('ad', 'Ad', 'text', user.ad), field('soyad', 'Soyad', 'text', user.soyad)],
                'put',
                (v) => v,
                profile,
              )
            }
          >
            Profili düzenle
          </Button>
          {teacher && (
            <Button
              onClick={() =>
                edit(
                  'Ofis numarası',
                  url + '/instructor-profile',
                  [field('ofisNo', 'Ofis', 'text', user.ofis_no, false)],
                  'patch',
                  (v) => v,
                  profile,
                )
              }
            >
              Ofis bilgisi
            </Button>
          )}
        </div>
      </Section>
      <Section title="Hesap güvenliği">
        <p>Parola değişince tüm oturumlarınız kapatılır.</p>
        <Button
          onClick={() =>
            edit(
              'Parola değiştir',
              url + '/password',
              [field('eski', 'Mevcut parola', 'password'), field('yeni', 'Yeni parola', 'password')],
              'put',
              (v) => v,
              () => endSession('Parolanız değiştirildi. Tekrar giriş yapın.'),
            )
          }
        >
          Parola değiştir
        </Button>
      </Section>
    </div>
  )
}
export function Notifications() {
  const { edit, count } = usePortal()
  const [unread, set] = useState(false)
  return (
    <>
      <Section
        title="Bildirim merkezi"
        action={
          <div className="actions">
            <Button onClick={() => set(!unread)}>{unread ? 'Tümünü göster' : 'Okunmayanlar'}</Button>
            {count > 0 && (
              <Button
                onClick={() =>
                  edit(
                    'Tüm bildirimler okundu olarak işaretlensin mi?',
                    '/notifications/read-all',
                    [],
                    'patch',
                  )
                }
              >
                Tümünü okundu işaretle
              </Button>
            )}
          </div>
        }
      >
        <Query url={'/notifications?unreadOnly=' + unread}>
          {(rows) =>
            rows.map((n) => (
              <div key={n.bildirimId} className="feed">
                <div className="d-flex align-items-center gap-2">
                  <Bell size={17} />
                  <strong>{format(n.bildirimTipi)}</strong> <small>{date(n.olusturmaTarihi)}</small>
                </div>
                <p>{n.mesaj}</p>
                {!n.okunduMu && (
                  <Button
                    onClick={() =>
                      edit(
                        'Bildirim okundu olarak işaretlensin mi?',
                        '/notifications/' + n.bildirimId + '/read',
                        [],
                        'patch',
                      )
                    }
                  >
                    Okundu işaretle
                  </Button>
                )}
              </div>
            ))
          }
        </Query>
      </Section>
      <Preferences />
    </>
  )
}

function Preferences() {
  const { edit, version } = usePortal()
  const preferences = useData('/notifications/preferences', version)
  const received = useData('/notifications', version)
  const types = new Set(['DERS_DUYURU'])
  for (const item of received.data || []) types.add(item.bildirimTipi)
  for (const item of preferences.data || []) types.add(item.bildirimTipi)
  function configure(type, pref) {
    edit(
      'Tercih • ' + format(type),
      '/notifications/preferences',
      [
        field('pushAktif', 'Anlık bildirim', 'checkbox', pref?.pushAktif ?? true),
        field('epostaAktif', 'E-posta', 'checkbox', pref?.epostaAktif ?? true),
      ],
      'put',
      (values) => ({ ...values, bildirimTipi: type }),
    )
  }
  return (
    <Section title="Bildirim tercihleri">
      <p>
        Kanal tercihleri hesabınıza kaydedilir. Yerel kurulumda bildirimler portal üzerinden iletilir.
      </p>
      {preferences.error ? (
        <div className="alert alert-danger">{preferences.error}</div>
      ) : !preferences.data ? (
        <small>Tercihler yükleniyor…</small>
      ) : (
        Array.from(types)
          .filter(Boolean)
          .map((type) => {
            const pref = preferences.data.find((p) => p.bildirimTipi === type)
            return (
              <div key={type} className="preference">
                <div>
                  <strong>{format(type)}</strong>
                  <small>
                    {pref
                      ? 'Anlık bildirim ' +
                        (pref.pushAktif ? 'açık' : 'kapalı') +
                        ' · E-posta ' +
                        (pref.epostaAktif ? 'açık' : 'kapalı')
                      : 'Varsayılan ayarlar'}
                  </small>
                </div>
                <Button onClick={() => configure(type, pref)}>Düzenle</Button>
              </div>
            )
          })
      )}
    </Section>
  )
}

const groupNames = [
  ['Kullanıcılar', ['kullanici', 'aktif', 'pasif', 'ogrenci', 'akademisyen']],
  [
    'Akademik yapı',
    ['fakulte', 'bolum', 'sinif', 'acilan_ders', 'aktif_donem', 'grup'],
  ],
  [
    'Ders etkinlikleri',
    ['iptal', 'ertelenen', 'soru', 'duyuru', 'dokuman', 'anket', 'proje_ekip', 'talep'],
  ],
]
function ReportSummary({ stats }) {
  const total = Number(stats.kullanici)
  const allKeys = groupNames.flatMap(([, fields]) => fields)
  const rest = Object.keys(stats).filter((k) => !allKeys.includes(k))
  const groups = rest.length ? [...groupNames, ['Diğer kayıtlar', rest]] : groupNames
  return (
    <>
      {total > 0 && (
        <div className="report-split">
          <div className="d-flex justify-content-between mb-2">
            <span>{stats.aktif} aktif kullanıcı</span>
            <span>{stats.pasif} pasif kullanıcı</span>
          </div>
          <div
            className="progress"
            role="progressbar"
            aria-label="Aktif kullanıcılar"
            aria-valuemin="0"
            aria-valuemax={total}
            aria-valuenow={stats.aktif}
          >
            <div className="progress-bar" style={{ width: (100 * stats.aktif) / total + '%' }} />
          </div>
        </div>
      )}
      {groups.map(([title, fields]) => (
        <div className="report-group" key={title}>
          <h3>{title}</h3>
          <div>
            {fields
              .filter((name) => stats[name] != null)
              .map((name) => (
                <div key={name}>
                  <span>{pretty(name)}</span>
                  <b>{format(stats[name])}</b>
                </div>
              ))}
          </div>
        </div>
      ))}
    </>
  )
}
