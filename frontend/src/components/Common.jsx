import React, { useState, useRef, useEffect } from 'react'
import { GraduationCap, Inbox, X, Search, Plus } from 'lucide-react'
import { usePortal } from '../context/Portal'
import { useData } from '../hooks/useData'

export const date = (value) =>
  value ? new Date(value).toLocaleString('tr-TR', { dateStyle: 'medium', timeStyle: 'short' }) : '—'
export function Brand() {
  return (
    <div className="brand">
      <GraduationCap size={44} strokeWidth={2.4} />
      SanalTemsilcim
    </div>
  )
}
export function Empty({ children = 'Henüz kayıt yok.' }) {
  return (
    <div className="empty">
      <Inbox />
      {children}
    </div>
  )
}
export function ErrorBox({ error }) {
  return error ? (
    <div role="alert" className="alert alert-danger">
      {error}
    </div>
  ) : null
}
export function Load({ state, children }) {
  if (state.error) return <ErrorBox error={state.error} />
  if (state.data === undefined)
    return (
      <div className="p-4 text-center">
        <span className="spinner-border spinner-border-sm me-2" />
        Yükleniyor…
      </div>
    )
  if (Array.isArray(state.data) && !state.data.length) return <Empty />
  return children(state.data)
}
export function Section({ title, action, children }) {
  return (
    <section className="panel">
      <div className="section-title">
        <h2>{title}</h2>
        {action}
      </div>
      {children}
    </section>
  )
}
export function Tag({ children }) {
  return <span className={'tag ' + children}>{format(children)}</span>
}
const names = {
  LEADER: 'Ekip lideri',
  MEMBER: 'Üye',
  DOCUMENT: 'Belge',
  GENERAL: 'Genel',
  READ: 'Okundu',
  OGRENCI_EKLE: 'Öğrenci ekleme',
  DERS_DUYURU: 'Ders duyurusu',
  CEVAP_ANAHTARI_YAYINDA: 'Cevap anahtarı yayında',
  DERS_IPTALI: 'Ders iptali',
  DERS_ERTELEME: 'Ders erteleme',
  PROGRAM_DEGISIKLIGI: 'Program değişikliği',
  REQUEST: 'Talep',
  COMPLAINT: 'Şikâyet',
  SUBMITTED: 'Gönderildi',
  IN_REVIEW: 'İncelemede',
  RESOLVED: 'Çözüldü',
  REJECTED: 'Reddedildi',
  OGRENCI: 'Öğrenci',
  ADMIN: 'Yönetici',
  AKADEMISYEN: 'Akademisyen',
  IPTAL_EDILDI: 'İptal edildi',
  ERTELENDI: 'Ertelendi',
  TAMAMLANDI: 'Tamamlandı',
  PLANLANDI: 'Planlandı',
  YAPILACAK: 'Yapılacak',
  Guz: 'Güz',
  Sali: 'Salı',
  Carsamba: 'Çarşamba',
  Persembe: 'Perşembe',
  ONAYLANDI: 'Onaylandı',
  BEKLIYOR: 'Bekliyor',
  REDDEDILDI: 'Reddedildi',
  NORMAL: 'Belge',
  ANSWER_KEY: 'Cevap anahtarı',
  COURSE_NOTE: 'Ders notu',
  SLIDE: 'Slayt',
}
export function format(v) {
  if (typeof v === 'boolean') return v ? 'Aktif' : 'Pasif'
  if (v == null) return '—'
  if (typeof v === 'object')
    return Object.entries(v)
      .map(([k, x]) => pretty(k) + ' • ' + format(x))
      .join(', ')
  if (/^\d{4}-\d\d-\d\dT/.test(v)) return date(v)
  if (/^\d{2}:\d{2}:00$/.test(v)) return v.slice(0, 5)
  if (/^\d{4}-\d{2}-\d{2}$/.test(v)) return new Date(v + 'T12:00:00').toLocaleDateString('tr-TR')
  return names[v] ?? String(v)
}
const labels = {
  program_id: 'Program no.',
  gun: 'Gün',
  degisimTarihi: 'İşlem zamanı',
  kullaniciId: 'Kullanıcı no.',
  requestId: 'Talep no.',
  createdAt: 'Oluşturma zamanı',
  updatedAt: 'Güncellenme zamanı',
  requestStatus: 'Durum',
  tarih: 'Tarih',
  islem_turu: 'İşlem türü',
  yetki_baslangic: 'Başlangıç',
  yetki_bitis: 'Bitiş',
  bitis_tarihi: 'Bitiş tarihi',
  kayit_tarihi: 'Kayıt tarihi',
  oturum_id: 'Oturum no.',
  sube_kodu: 'Şube',
  program_degisikligi: 'Program değişikliği',
  bildirimTipi: 'Bildirim türü',
  pushAktif: 'Anlık bildirim',
  epostaAktif: 'E-posta',
  donem_tipi: 'Dönem',
  kayitli: 'Kayıtlı',
  tip: 'Tür',
  onceki_durum: 'Önceki durum',
  yeni_durum: 'Yeni durum',
  degistiren_id: 'Değiştiren',
  degisim_tarihi: 'Değişiklik tarihi',
  eski_durum: 'Önceki durum',
  yeni_baslangic: 'Yeni başlangıç',
  eski_baslangic: 'Önceki başlangıç',
  tam_adi: 'Ad soyad',
  basari: 'Başarı',
  ortalama: 'Ortalama',
  basarisiz: 'Başarısız',
  islem_tipi: 'İşlem tipi',
  hedef_id: 'Hedef no.',
  hedef_tablo: 'Hedef tablo',
  zaman_damgasi: 'İşlem zamanı',
  ogrenci_sayisi: 'Öğrenci sayısı',
  doluluk_yuzdesi: 'Doluluk (%)',
  kullanici_id: 'Kullanıcı no.',
  aktif_mi: 'Durum',
  oda_kodu: 'Oda kodu',
  oldStatus: 'Önceki durum',
  newStatus: 'Yeni durum',
  changedBy: 'Değiştiren',
  changedAt: 'İşlem zamanı',
  grup_id: 'Grup no.',
  id: 'No.',
  acilan_ders_id: 'Şube no.',
  ogrenci_id: 'Öğrenci no.',
  derslik_id: 'Derslik no.',
  donem_id: 'Dönem no.',
  baslangic_saati: 'Başlangıç',
  bitis_saati: 'Bitiş',
  sonlandirma_tarihi: 'Bitiş tarihi',
  aktif_donem: 'Aktif dönem no.',
  acilan_ders: 'Açılan ders',
  proje_ekip: 'Proje ekibi',
  basarili: 'Başarılı',
  akademisyen_id: 'Akademisyen no.',
  danisman_id: 'Danışman no.',
  sinif_id: 'Sınıf no.',
  kurumsal_eposta: 'E-posta',
  okul_no_veya_sicil: 'Okul no. / sicil',
  ders_kodu: 'Ders kodu',
  ders_adi: 'Ders adı',
  akts: 'AKTS',
  donem: 'Dönem',
  kontenjan: 'Kontenjan',
  bina_adi: 'Bina adı',
  bolum_kodu: 'Bölüm kodu',
  bolum_id: 'Bölüm no.',
  fakulte_id: 'Fakülte no.',
  ders_id: 'Ders no.',
  duzey: 'Düzey',
  sinif_duzeyi: 'Sınıf düzeyi',
  ogrenci: 'Öğrenci',
  bolum: 'Bölüm',
  kullanici: 'Kullanıcı',
  dokuman: 'Belge',
  gno: 'GNO',
  yil: 'Yıl',
  giris_yili: 'Giriş yılı',
  baslangic: 'Başlangıç',
  bitis: 'Bitiş',
  aciklama: 'Açıklama',
}
export function pretty(key) {
  if (labels[key]) return labels[key]
  const label = key
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/_id$/, ' no.')
    .replaceAll('_', ' ')
    .toLocaleLowerCase('tr')
  return label[0].toLocaleUpperCase('tr') + label.slice(1)
}
export function DataTable({ rows, columns, actions }) {
  const [filter, set] = useState('')
  const [sort, order] = useState({ key: '', dir: 1 })
  if (!rows.length) return <Empty />
  const list = rows.filter((row) =>
    Object.values(row)
      .map(format)
      .join(' ')
      .toLocaleLowerCase('tr')
      .includes(filter.toLocaleLowerCase('tr')),
  )
  if (sort.key)
    list.sort(
      (a, b) =>
        sort.dir * format(a[sort.key]).localeCompare(format(b[sort.key]), 'tr', { numeric: true }),
    )
  const cols =
    columns ||
    Object.fromEntries([...new Set(rows.flatMap((row) => Object.keys(row)))].map((k) => [k, pretty(k)]))
  return (
    <>
      {(rows.length > 4 || filter) && (
        <label className="search">
          <Search size={17} />
          <input
            className="form-control"
            placeholder="Tabloda ara"
            value={filter}
            onChange={(e) => set(e.target.value)}
          />
        </label>
      )}
      <div className="table-responsive">
        <table className="table align-middle">
          <thead>
            <tr>
              {Object.entries(cols).map(([k, label]) => (
                <th key={k}>
                  <button onClick={() => order({ key: k, dir: sort.key === k ? -sort.dir : 1 })}>
                    {label} {sort.key === k ? (sort.dir === 1 ? '↑' : '↓') : '↕'}
                  </button>
                </th>
              ))}
              {actions && <th>İşlemler</th>}
            </tr>
          </thead>
          <tbody>
            {list.map((row, i) => (
              <tr key={i}>
                {Object.keys(cols).map((k) => (
                  <td key={k}>{format(row[k])}</td>
                ))}
                {actions && (
                  <td>
                    <div className="actions">{actions(row)}</div>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {!list.length && <Empty>Aramayla eşleşen kayıt yok.</Empty>}
    </>
  )
}
export function Query({ url, children, columns, actions }) {
  const { version } = usePortal()
  const state = useData(url, version)
  return (
    <Load state={state}>
      {children ||
        ((rows) => (
          <DataTable rows={Array.isArray(rows) ? rows : [rows]} columns={columns} actions={actions} />
        ))}
    </Load>
  )
}
export function Dialog({ title, children, close }) {
  const ref = useRef()
  useEffect(() => {
    const dialog = ref.current
    dialog.showModal()
    return () => dialog.close()
  }, [])
  return (
    <dialog ref={ref} onCancel={close}>
      <div className="section-title">
        <h2>{title}</h2>
        <button aria-label="Kapat" className="icon" onClick={close}>
          <X />
        </button>
      </div>
      {children}
    </dialog>
  )
}
export function Button({ children, onClick, primary = false, disabled = false, danger = false }) {
  return (
    <button
      type="button"
      disabled={disabled}
      className={'btn ' + (primary ? 'btn-primary' : danger ? 'btn-outline-danger' : 'btn-light')}
      onClick={onClick}
    >
      {primary && <Plus size={16} />}
      {children}
    </button>
  )
}
