import { useEffect, useState } from 'react';
import { Save, X } from 'lucide-react';
import { useNavigate, useParams } from 'react-router-dom';
import { PageHeader } from '@/components/AppLayout';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Field, Input } from '@/components/ui/input';
import { SegOpt } from '@/components/ui/seg';
import { Hata, Yukleniyor } from '@/components/ui/durum';
import OgrenciIslemYetkileri from '@/components/OgrenciIslemYetkileri';
import { paketService } from '@/services';
import { apiHata } from '@/lib/api';
import { MODUL_LABEL, ModulIkon, OGRENCI_ISLEM_YETKILERI, TUM_MODULLER } from '@/lib/yetki';
import { useHata, useToast } from '@/context/ToastContext';

/** Paket oluşturma (/paketler/yeni) ve düzenleme (/paketler/:id); yalnızca süper admin. */
export default function PaketFormPage() {
  const { id } = useParams();
  const duzenleme = Boolean(id);
  const navigate = useNavigate();
  const [ad, setAd] = useState('');
  const [limit, setLimit] = useState('');
  const [sahaLimit, setSahaLimit] = useState('');
  const [moduller, setModuller] = useState([]);
  const [isletmeSayisi, setIsletmeSayisi] = useState(0);
  const [hata, setHata] = useHata();
  const toast = useToast();
  const [yukleniyor, setYukleniyor] = useState(duzenleme);
  const [kaydediyor, setKaydediyor] = useState(false);

  useEffect(() => {
    if (!duzenleme) return;
    paketService
      .get(id)
      .then((p) => {
        setAd(p.ad);
        setLimit(p.kullaniciLimiti == null ? '' : String(p.kullaniciLimiti));
        setSahaLimit(p.sahaLimiti == null ? '' : String(p.sahaLimiti));
        setModuller(p.moduller);
        setIsletmeSayisi(p.isletmeSayisi);
      })
      .catch((e) => setHata(apiHata(e), { sessiz: true }))
      .finally(() => setYukleniyor(false));
  }, [id]);

  // Öğrenci detay kartları Öğrenciler menüsü olmadan anlamsızdır; menü kapanınca düşer
  const togla = (m) =>
    setModuller((onceki) => {
      const sonraki = onceki.includes(m) ? onceki.filter((x) => x !== m) : [...onceki, m];
      return sonraki.includes('OGRENCI') ? sonraki : sonraki.filter((x) => !OGRENCI_ISLEM_YETKILERI.includes(x));
    });

  const kaydet = async (e) => {
    e.preventDefault();
    setHata('');
    setKaydediyor(true);
    const body = { ad: ad.trim(), kullaniciLimiti: limit === '' ? null : Number(limit), sahaLimiti: sahaLimit === '' ? null : Number(sahaLimit), moduller };
    try {
      if (duzenleme) {
        await paketService.update(id, body);
        toast.basari('Paket güncellendi.');
      } else {
        await paketService.create(body);
        toast.basari('Paket oluşturuldu.');
      }
      navigate('/paketler', { replace: true });
    } catch (err) {
      setHata(apiHata(err));
    } finally {
      setKaydediyor(false);
    }
  };

  if (yukleniyor) return <Yukleniyor />;

  return (
    <div>
      <PageHeader kicker="Platform" baslik={duzenleme ? 'Paketi düzenle' : 'Yeni paket'} sade />
      <Hata mesaj={hata} />

      <form onSubmit={kaydet} className="max-w-[640px]">
        <Card className="gap-3.5">
          <h4 className="text-[22px]">Paket</h4>
          <Field label="Paket adı">
            <Input type="text" placeholder="Örn. Rezervasyon" value={ad} onChange={(e) => setAd(e.target.value)} required />
          </Field>
          <Field label="Kullanıcı limiti">
            <Input
              type="number"
              min={1}
              inputMode="numeric"
              placeholder="Boş bırakılırsa sınırsız"
              value={limit}
              onChange={(e) => setLimit(e.target.value)}
            />
            <p className="m-0 mt-1.5 text-[13px] text-ink/55">
              Admin dahil, işletmede aynı anda aktif olabilecek en fazla kullanıcı sayısı. Pasif kullanıcılar sayılmaz.
            </p>
          </Field>

          <Field label="Saha limiti">
            <Input
              type="number"
              min={1}
              inputMode="numeric"
              placeholder="Boş bırakılırsa sınırsız"
              value={sahaLimit}
              onChange={(e) => setSahaLimit(e.target.value)}
            />
            <p className="m-0 mt-1.5 text-[13px] text-ink/55">
              İşletmede aynı anda aktif olabilecek en fazla saha sayısı. Pasif sahalar sayılmaz.
            </p>
          </Field>

          <Field label="Açık menüler">
            <p className="m-0 mb-1.5 text-[13px] text-ink/55">
              Panel, takvim, rezervasyon, rapor ve personel her pakette açıktır. Raporda yalnızca açık menülere ait sekmeler görünür.
            </p>
            <div className="flex flex-wrap gap-2">
              {TUM_MODULLER.map((m) => (
                <SegOpt key={m} active={moduller.includes(m)} onClick={() => togla(m)} className="border border-divider border-l!">
                  <ModulIkon modul={m} />
                  <span>{MODUL_LABEL[m]}</span>
                </SegOpt>
              ))}
            </div>
          </Field>
          {moduller.includes('OGRENCI') ? (
            <Field label="Öğrenci detay kartları">
              <OgrenciIslemYetkileri yetkiler={moduller} onTogla={togla} />
            </Field>
          ) : null}

          {duzenleme && isletmeSayisi > 0 ? (
            <p className="m-0 text-[13.5px] text-ink/55">
              Bu pakette {isletmeSayisi} işletme var; değişiklik hepsine hemen yansır. Kapatılan menülerin personel yetkileri silinmez,
              yalnızca menü yeniden açılana kadar çalışmaz. Limitler düşürülürse mevcut kullanıcı ve sahalar kalır, yenisi eklenemez.
            </p>
          ) : null}

          <div className="mt-1 flex gap-2">
            <Button type="submit" variant="primary" className="flex-1" disabled={kaydediyor || !ad.trim()}>
              <Save size={16} strokeWidth={1.5} />
              <span>{kaydediyor ? 'Kaydediliyor…' : 'Paketi kaydet'}</span>
            </Button>
            <Button variant="cerceveHata" onClick={() => navigate('/paketler')}>
              <X size={16} strokeWidth={1.5} />
              <span>Vazgeç</span>
            </Button>
          </div>
        </Card>
      </form>
    </div>
  );
}
