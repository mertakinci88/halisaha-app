import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import { PageHeader } from '@/components/AppLayout';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Tag } from '@/components/ui/tag';
import { Table, Th, Td, Tr, Bos } from '@/components/ui/table';
import { Hata, Yukleniyor } from '@/components/ui/durum';
import { ConfirmDialog } from '@/components/ui/dialog';
import { rezervasyonService, sahaService } from '@/services';
import { apiHata } from '@/lib/api';
import { useHata, useToast } from '@/context/ToastContext';
import { tl } from '@/lib/format';
import { useAuth } from '@/context/AuthContext';

export default function SahaListePage() {
  const navigate = useNavigate();
  const { kullanici: ben } = useAuth();
  const [sahalar, setSahalar] = useState([]);
  const [hata, setHata] = useHata();
  const toast = useToast();
  const [yukleniyor, setYukleniyor] = useState(true);
  const [silinecek, setSilinecek] = useState(null);
  const [pasifUyarisi, setPasifUyarisi] = useState(null);
  const [gecmisUyarisi, setGecmisUyarisi] = useState(null);
  const [kontrolEdilenId, setKontrolEdilenId] = useState(null);

  // Paketin saha limiti: yalnızca aktif sahalar sayılır
  const limit = ben?.sahaLimiti ?? null;
  const aktifSayisi = sahalar.filter((s) => s.durum === 'AKTIF').length;
  const limitDolu = limit !== null && aktifSayisi >= limit;
  const limitMesaji = `Paketinizde (${ben?.paketAd}) en fazla ${limit} aktif saha olabilir. Daha fazlasına ihtiyacınız varsa bir üst pakete geçebilirsiniz.`;

  const yukle = () => {
    setYukleniyor(true);
    setHata('');
    sahaService
      .list()
      .then(setSahalar)
      .catch((e) => setHata(apiHata(e), { sessiz: true }))
      .finally(() => setYukleniyor(false));
  };

  useEffect(yukle, []);

  const silBaslat = async (s) => {
    setKontrolEdilenId(s.id);
    try {
      const rezervasyonlar = await rezervasyonService.list({ sahaId: s.id });
      if (rezervasyonlar.some((r) => r.durum === 'AKTIF')) {
        setPasifUyarisi(s);
      } else if (rezervasyonlar.length > 0) {
        setGecmisUyarisi(s);
      } else {
        setSilinecek(s);
      }
    } catch (e) {
      setHata(apiHata(e));
    } finally {
      setKontrolEdilenId(null);
    }
  };

  const sil = async () => {
    const s = silinecek || pasifUyarisi || gecmisUyarisi;
    setSilinecek(null);
    setPasifUyarisi(null);
    setGecmisUyarisi(null);
    try {
      await sahaService.remove(s.id);
      toast.basari('Saha silindi.');
      yukle();
    } catch (e) {
      setHata(apiHata(e));
    }
  };

  return (
    <div>
      <PageHeader kicker="Tanımlar" baslik="Sahalar" />
      <Hata mesaj={hata} onTekrar={yukle} />

      <Card className="gap-3.5">
        <div className="flex flex-wrap items-center gap-2.5">
          <h4 className="text-[22px]">Saha listesi</h4>
          {limit !== null ? (
            <span className="ml-2 text-[13.5px] tabular-nums text-ink/60">{aktifSayisi} / {limit} aktif saha</span>
          ) : null}
          <Button
            variant="primary"
            className="ml-auto"
            disabled={limitDolu}
            title={limitDolu ? limitMesaji : undefined}
            onClick={() => navigate('/sahalar/yeni')}
          >
            <Plus size={16} strokeWidth={1.5} />
            <span>Yeni saha</span>
          </Button>
        </div>
        {limitDolu ? <p className="m-0 -mt-1.5 text-[13.5px] text-ink/60">{limitMesaji}</p> : null}

        {yukleniyor ? (
          <Yukleniyor />
        ) : (
          <Table kart>
            <thead>
              <tr>
                <Th>Saha adı</Th>
                <Th>Durum</Th>
                <Th className="text-right">Saatlik ücret</Th>
                <Th />
              </tr>
            </thead>
            <tbody>
              {sahalar.length === 0 ? (
                <Bos colSpan={4}>Saha kaydı bulunamadı.</Bos>
              ) : (
                sahalar.map((s) => (
                  <Tr key={s.id}>
                    <Td tam className="font-semibold sm:font-normal">{s.ad}</Td>
                    <Td etiket="Durum">
                      <Tag tone={s.durum === 'AKTIF' ? 'accent' : 'neutral'}>
                        {s.durum === 'AKTIF' ? 'Aktif' : 'Pasif'}
                      </Tag>
                    </Td>
                    <Td etiket="Saatlik ücret" className="text-right tabular-nums">{tl(s.saatlikUcret)}</Td>
                    <Td tam className="text-right">
                      <div className="flex justify-end gap-1 whitespace-nowrap max-sm:justify-start">
                        <Button variant="cerceve" size="sm" onClick={() => navigate('/sahalar/' + s.id)}>
                          <Pencil size={14} strokeWidth={1.5} />
                          <span>Güncelle</span>
                        </Button>
                        <Button
                          variant="cerceveHata"
                          size="sm"
                          disabled={kontrolEdilenId === s.id}
                          onClick={() => silBaslat(s)}
                        >
                          <Trash2 size={14} strokeWidth={1.5} />
                          <span>Sil</span>
                        </Button>
                      </div>
                    </Td>
                  </Tr>
                ))
              )}
            </tbody>
          </Table>
        )}
      </Card>

      <ConfirmDialog
        open={!!silinecek}
        title="Saha silinsin mi?"
        description="Bu işlem geri alınamaz."
        isim={silinecek?.ad}
        confirmLabel="Sil"
        tehlikeli
        onConfirm={sil}
        onCancel={() => setSilinecek(null)}
      />

      <ConfirmDialog
        open={!!pasifUyarisi}
        title="Bu sahaya ait rezervasyonlar bulunuyor"
        description="Silmeniz durumunda saha pasif duruma geçecektir. Pasif duruma çekilen sahalar rezervasyon ve takvim ekranlarında gösterilmez. Emin misiniz?"
        isim={pasifUyarisi?.ad}
        confirmLabel="Pasife al"
        onConfirm={sil}
        onCancel={() => setPasifUyarisi(null)}
      />

      <ConfirmDialog
        open={!!gecmisUyarisi}
        title="Bu sahaya ait geçmiş rezervasyon kayıtları bulunuyor"
        description="Silmeniz durumunda saha pasif duruma alınacaktır. Emin misiniz?"
        isim={gecmisUyarisi?.ad}
        confirmLabel="Pasife al"
        onConfirm={sil}
        onCancel={() => setGecmisUyarisi(null)}
      />
    </div>
  );
}
