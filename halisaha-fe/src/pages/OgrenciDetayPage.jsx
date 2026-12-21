import { useEffect, useState } from 'react';
import { CircleCheck, CirclePause, Save, Trash2, X } from 'lucide-react';
import { useNavigate, useParams } from 'react-router-dom';
import { PageHeader } from '@/components/AppLayout';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Field, Input, Select, Textarea, TelInput } from '@/components/ui/input';
import { telRakam, tarihSaat } from '@/lib/format';
import { ConfirmDialog } from '@/components/ui/dialog';
import { Seg, SegOpt } from '@/components/ui/seg';
import { Hata, Yukleniyor } from '@/components/ui/durum';
import { grupService, ogrenciService } from '@/services';
import { apiHata } from '@/lib/api';
import { KartBildirimi, useHata, useToast } from '@/context/ToastContext';
import { useAuth } from '@/context/AuthContext';
import EnvanterSatisKarti from '@/components/EnvanterSatisKarti';
import OgrenciTransferKarti from '@/components/OgrenciTransferKarti';
import OgrenciOdemeKarti from '@/components/OgrenciOdemeKarti';
import OgrenciYoklamaKarti from '@/components/OgrenciYoklamaKarti';

const BOS = {
  grupId: '',
  adSoyad: '',
  dogumTarih: '',
  veliAdSoyad: '',
  veliTelNo: '',
  durum: 'AKTIF',
  antrenmanGunSayisi: 2,
  not: '',
};

const tarihGirdisi = (v) => (v ? String(v).slice(0, 10) : '');

export default function OgrenciDetayPage() {
  const { yetkiVar, isAdmin } = useAuth();
  const { id } = useParams();
  const navigate = useNavigate();
  const [gruplar, setGruplar] = useState([]);
  const [form, setForm] = useState(BOS);
  const [grupId, setGrupId] = useState(''); // kayıtlı grup (form alanı değil; transfer kartı bunu kullanır)
  const [hata, setHata] = useHata();
  const toast = useToast();
  const [yukleniyor, setYukleniyor] = useState(true);
  const [kaydediyor, setKaydediyor] = useState(false);
  const [kayitTarih, setKayitTarih] = useState('');
  const [silOnay, setSilOnay] = useState(false);

  const set = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  useEffect(() => {
    grupService
      .list()
      .then(setGruplar)
      .catch((e) => setHata(apiHata(e), { sessiz: true }));
  }, []);

  useEffect(() => {
    ogrenciService
      .get(id)
      .then((o) => {
        setGrupId(o.grupId ? String(o.grupId) : '');
        setKayitTarih(o.kayitTarih || '');
        setForm({
          grupId: o.grupId ? String(o.grupId) : '',
          adSoyad: o.adSoyad || '',
          dogumTarih: tarihGirdisi(o.dogumTarih),
          veliAdSoyad: o.veliAdSoyad || '',
          veliTelNo: telRakam(o.veliTelNo),
          durum: o.durum || 'AKTIF',
          antrenmanGunSayisi: o.antrenmanGunSayisi || 2,
          not: o.not || '',
        });
      })
      .catch((e) => setHata(apiHata(e), { sessiz: true }))
      .finally(() => setYukleniyor(false));
  }, [id]);

  const kaydet = async (e) => {
    e.preventDefault();
    setHata('');
    setKaydediyor(true);
    try {
      await ogrenciService.update(id, {
        grupId: form.grupId ? Number(form.grupId) : null,
        adSoyad: form.adSoyad.trim(),
        dogumTarih: form.dogumTarih || null,
        veliAdSoyad: form.veliAdSoyad.trim() || null,
        veliTelNo: form.veliTelNo ? '0' + form.veliTelNo : null,
        durum: form.durum,
        antrenmanGunSayisi: Number(form.antrenmanGunSayisi) || null,
        not: form.not.trim() || null,
      });
      toast.basari('Öğrenci bilgileri güncellendi.');
      navigate('/ogrenciler', { replace: true });
    } catch (err) {
      setHata(apiHata(err));
    } finally {
      setKaydediyor(false);
    }
  };

  const sil = async () => {
    setSilOnay(false);
    setHata('');
    try {
      await ogrenciService.remove(id);
      toast.basari('Öğrenci silindi.');
      navigate('/ogrenciler', { replace: true });
    } catch (err) {
      setHata(apiHata(err));
    }
  };

  if (yukleniyor) return <Yukleniyor />;

  return (
    <div>
      <PageHeader kicker="Okul" baslik="Öğrenci detayı" />
      <Hata mesaj={hata} />

      <form
        onSubmit={kaydet}
        className="grid items-start gap-5 [grid-template-columns:repeat(auto-fit,minmax(min(300px,100%),1fr))]"
      >
        <Card className="gap-3.5">
          <div className="grid gap-x-10 gap-y-5 md:grid-cols-2">
            <div className="grid content-start gap-3.5">
              <h4 className="text-[22px]">Öğrenci bilgileri</h4>

              <Field label="Ad soyad">
                <Input
                  type="text"
                  placeholder="Örn. Ali Demir"
                  value={form.adSoyad}
                  onChange={(e) => set('adSoyad', e.target.value)}
                  required
                />
              </Field>

              <div className="grid grid-cols-2 gap-3">
                <Field label="Doğum tarihi">
                  <Input type="date" value={form.dogumTarih} onChange={(e) => set('dogumTarih', e.target.value)} />
                </Field>
                <Field label="Grup">
                  <Select
                    value={form.grupId}
                    onChange={(e) => set('grupId', e.target.value)}
                    disabled={Boolean(grupId)}
                    title={grupId ? 'Grup değişikliği için aşağıdaki Transfer bilgileri bölümünü kullanın' : undefined}
                    className="disabled:bg-neutral-200 disabled:text-ink/60"
                  >
                    <option value="">Grup seçilmedi</option>
                    {gruplar.map((g) => (
                      <option key={g.id} value={g.id}>
                        {g.ad}
                      </option>
                    ))}
                  </Select>
                </Field>
              </div>

              <div className="grid gap-3 min-[430px]:grid-cols-2">
                <Field label="Haftalık antrenman günü">
                  <Select
                    value={form.antrenmanGunSayisi}
                    onChange={(e) => set('antrenmanGunSayisi', Number(e.target.value))}
                  >
                    {[...new Set([2, 3, 4, Number(form.antrenmanGunSayisi)])].sort().map((n) => (
                      <option key={n} value={n}>
                        {n} gün
                      </option>
                    ))}
                  </Select>
                </Field>
                <Field label="Durum">
                  <Seg className="w-full">
                    <SegOpt active={form.durum === 'AKTIF'} tone="basari" onClick={() => set('durum', 'AKTIF')} className="flex-1">
                      <CircleCheck size={16} strokeWidth={1.5} />
                      <span>Aktif</span>
                    </SegOpt>
                    <SegOpt active={form.durum === 'PASIF'} tone="notr" onClick={() => set('durum', 'PASIF')} className="flex-1">
                      <CirclePause size={16} strokeWidth={1.5} />
                      <span>Pasif</span>
                    </SegOpt>
                  </Seg>
                </Field>
              </div>
            </div>
            <div className="grid content-start gap-3.5 border-t border-divider pt-5 md:border-t-0 md:pt-0">
              <h4 className="text-[22px]">Veli bilgileri</h4>

              <div className="grid grid-cols-2 gap-3">
                <Field label="Veli ad soyad">
                  <Input
                    type="text"
                    placeholder="Örn. Hakan Demir"
                    value={form.veliAdSoyad}
                    onChange={(e) => set('veliAdSoyad', e.target.value)}
                  />
                </Field>
                <Field label="Veli telefon">
                  <TelInput value={form.veliTelNo} onChange={(v) => set('veliTelNo', v)} />
                </Field>
              </div>

              <Field label="Not">
                <Textarea
                  placeholder="Sağlık durumu, izin bilgisi vb."
                  value={form.not}
                  onChange={(e) => set('not', e.target.value)}
                />
              </Field>
            </div>
          </div>

          {kayitTarih ? (
            <div className="md:max-w-[calc(50%-20px)]">
              <Field label="Kayıt tarihi">
                <Input type="text" value={tarihSaat(kayitTarih)} readOnly disabled />
              </Field>
            </div>
          ) : null}

          <div className="mt-1.5 flex gap-2">
            <Button type="submit" variant="primary" className="flex-1 md:flex-none" disabled={kaydediyor}>
              <Save size={16} strokeWidth={1.5} />
              <span>{kaydediyor ? 'Kaydediliyor…' : 'Kaydet'}</span>
            </Button>
            <Button variant="cerceveHata" onClick={() => navigate('/ogrenciler')}>
              <X size={16} strokeWidth={1.5} />
              <span>Vazgeç</span>
            </Button>
            {isAdmin ? (
              <Button variant="danger" className="ml-auto" onClick={() => setSilOnay(true)}>
                <Trash2 size={16} strokeWidth={1.5} />
                <span>Sil</span>
              </Button>
            ) : null}
          </div>
        </Card>
      </form>

      <ConfirmDialog
        open={silOnay}
        tehlikeli
        title="Öğrenci silinsin mi?"
        description="Öğrencinin bilgileri, yoklamaları ve transferleri kalıcı olarak silinir. Ödemeleri ve envanter satışları gelir raporlarında 'silinmiş öğrenci' olarak kalır; envanter stoğu değişmez. Bu işlem geri alınamaz."
        isim={form.adSoyad}
        confirmLabel="Sil"
        onConfirm={sil}
        onCancel={() => setSilOnay(false)}
      />

      {/* Kartlar personelin öğrenci işlem yetkisine göre görünür (admin hepsini görür) */}
      {yetkiVar('OGRENCI_TRANSFER') ? <KartBildirimi><OgrenciTransferKarti ogrenciId={id} grupId={grupId} /></KartBildirimi> : null}

      {yetkiVar('OGRENCI_YOKLAMA') ? <KartBildirimi><OgrenciYoklamaKarti ogrenciId={id} /></KartBildirimi> : null}

      {yetkiVar('OGRENCI_ODEME') ? <KartBildirimi><OgrenciOdemeKarti ogrenciId={id} /></KartBildirimi> : null}

      {yetkiVar('OGRENCI_ENVANTER') ? <KartBildirimi><EnvanterSatisKarti ogrenciId={id} /></KartBildirimi> : null}
    </div>
  );
}
