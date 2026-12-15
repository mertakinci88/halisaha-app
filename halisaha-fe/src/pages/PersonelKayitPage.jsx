import { useState } from 'react';
import { Save, ShieldCheck, User, X } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { PageHeader } from '@/components/AppLayout';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Field, Input } from '@/components/ui/input';
import { Seg, SegOpt } from '@/components/ui/seg';
import { Hata } from '@/components/ui/durum';
import { kullaniciService } from '@/services';
import { apiHata } from '@/lib/api';
import { useHata, useToast } from '@/context/ToastContext';
import GrupYetkiSecici from '@/components/GrupYetkiSecici';
import { useAuth } from '@/context/AuthContext';
import OgrenciIslemYetkileri from '@/components/OgrenciIslemYetkileri';
import { grupYetkisiGecerli, MODUL_LABEL, ModulIkon, OGRENCI_ISLEM_YETKILERI, TUM_MODULLER } from '@/lib/yetki';

export default function PersonelKayitPage() {
  const navigate = useNavigate();
  const { yetkiVar } = useAuth();
  const [form, setForm] = useState({ adSoyad: '', kullaniciAdi: '', sifre: '', rol: 'PERSONEL' });
  const [yetkiler, setYetkiler] = useState([]);
  const [grupYetki, setGrupYetki] = useState({ kisitli: false, grupIdleri: [] });
  const [hata, setHata] = useHata();
  const toast = useToast();
  const [kaydediyor, setKaydediyor] = useState(false);

  const set = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const yetkiSecTogla = (modul) =>
    setYetkiler((p) => {
      const yeni = p.includes(modul) ? p.filter((m) => m !== modul) : [...p, modul];
      // Öğrenciler menüsü kapanınca öğrenci işlem yetkileri de düşer
      return yeni.includes('OGRENCI') ? yeni : yeni.filter((m) => !OGRENCI_ISLEM_YETKILERI.includes(m));
    });

  const kaydet = async (e) => {
    e.preventDefault();
    setHata('');
    const grupKisitli = form.rol === 'PERSONEL' && grupYetkisiGecerli(yetkiler) && grupYetki.kisitli;
    if (grupKisitli && grupYetki.grupIdleri.length === 0) {
      setHata('Seçili gruplar seçildiyse en az bir grup işaretleyin.');
      return;
    }
    setKaydediyor(true);
    try {
      await kullaniciService.create({
        adSoyad: form.adSoyad.trim(),
        kullaniciAdi: form.kullaniciAdi.trim(),
        sifre: form.sifre,
        rol: form.rol,
        yetkiler: form.rol === 'PERSONEL' ? yetkiler : [],
        grupKisitli,
        grupIdleri: grupKisitli ? grupYetki.grupIdleri : [],
      });
      toast.basari('Personel oluşturuldu.');
      navigate('/personel', { replace: true });
    } catch (err) {
      setHata(apiHata(err));
    } finally {
      setKaydediyor(false);
    }
  };

  return (
    <div>
      <PageHeader kicker="Yönetim" baslik="Yeni personel" />
      <Hata mesaj={hata} />

      <form onSubmit={kaydet} className="max-w-[560px]">
        <Card className="gap-3.5">
          <h4 className="text-[22px]">Kullanıcı bilgileri</h4>

          <Field label="Ad soyad">
            <Input
              type="text"
              placeholder="Örn. Ayşe Yılmaz"
              value={form.adSoyad}
              onChange={(e) => set('adSoyad', e.target.value)}
              required
            />
          </Field>

          <div className="grid grid-cols-2 gap-3">
            <Field label="Kullanıcı adı">
              <Input
                type="text"
                autoComplete="off"
                placeholder="ayse.yilmaz"
                value={form.kullaniciAdi}
                onChange={(e) => set('kullaniciAdi', e.target.value)}
                required
              />
            </Field>
            <Field label="Şifre">
              <Input
                type="password"
                autoComplete="new-password"
                minLength={6}
                value={form.sifre}
                onChange={(e) => set('sifre', e.target.value)}
                required
              />
            </Field>
          </div>

          <Field label="Rol">
            <Seg className="w-full">
              <SegOpt active={form.rol === 'PERSONEL'} tone="notr" onClick={() => set('rol', 'PERSONEL')} className="flex-1">
                <User size={16} strokeWidth={1.5} />
                <span>Personel</span>
              </SegOpt>
              <SegOpt active={form.rol === 'ADMIN'} onClick={() => set('rol', 'ADMIN')} className="flex-1">
                <ShieldCheck size={16} strokeWidth={1.5} />
                <span>Admin</span>
              </SegOpt>
            </Seg>
          </Field>

          {form.rol === 'PERSONEL' ? (
            <>
            <Field label="Başlangıç menü yetkileri">
              <p className="m-0 mb-1.5 text-[13px] text-ink/55">
                Personel varsayılan olarak yalnızca rezervasyon alabilir. İhtiyaç oldukça buradan veya
                personel listesinden diğer menüleri açabilirsiniz.
              </p>
              <div className="flex flex-wrap gap-2">
                {TUM_MODULLER.filter((m) => yetkiVar(m)).map((m) => (
                  <SegOpt
                    key={m}
                    active={yetkiler.includes(m)}
                    onClick={() => yetkiSecTogla(m)}
                    className="border border-divider border-l!"
                  >
                    <ModulIkon modul={m} />
                    <span>{MODUL_LABEL[m]}</span>
                  </SegOpt>
                ))}
              </div>
            </Field>
            {yetkiler.includes('OGRENCI') ? (
              <Field label="Öğrenci işlem yetkileri">
                <p className="m-0 mb-1.5 text-[13px] text-ink/55">
                  Öğrenci detayında hangi kartları görüp işlem yapabileceği. İşaretlenmeyen kart hiç görünmez.
                </p>
                <OgrenciIslemYetkileri yetkiler={yetkiler} onTogla={yetkiSecTogla} izinli={OGRENCI_ISLEM_YETKILERI.filter((m) => yetkiVar(m))} />
              </Field>
            ) : null}
            {grupYetkisiGecerli(yetkiler) ? (
              <Field label="Grup yetkisi">
                <GrupYetkiSecici value={grupYetki} onChange={setGrupYetki} />
              </Field>
            ) : null}
            </>
          ) : (
            <p className="m-0 text-[13.5px] text-ink/55">Admin kullanıcılar tüm menülere otomatik erişir.</p>
          )}

          <div className="mt-1 flex gap-2">
            <Button type="submit" variant="primary" className="flex-1" disabled={kaydediyor}>
              <Save size={16} strokeWidth={1.5} />
              <span>{kaydediyor ? 'Kaydediliyor…' : 'Kullanıcıyı kaydet'}</span>
            </Button>
            <Button variant="cerceveHata" onClick={() => navigate('/personel')}>
              <X size={16} strokeWidth={1.5} />
              <span>Vazgeç</span>
            </Button>
          </div>
        </Card>
      </form>
    </div>
  );
}
