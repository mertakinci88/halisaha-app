import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Plus, Power, PowerOff, Settings } from 'lucide-react';
import { PageHeader } from '@/components/AppLayout';
import { Card } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Tag } from '@/components/ui/tag';
import { Table, Th, Td, Tr, Bos } from '@/components/ui/table';
import { Hata, Yukleniyor } from '@/components/ui/durum';
import { paketService } from '@/services';
import { apiHata } from '@/lib/api';
import { MODUL_LABEL, TUM_MODULLER } from '@/lib/yetki';
import { useHata, useToast } from '@/context/ToastContext';

export default function PaketListePage() {
  const navigate = useNavigate();
  const [paketler, setPaketler] = useState([]);
  const [hata, setHata] = useHata();
  const toast = useToast();
  const [yukleniyor, setYukleniyor] = useState(true);
  const [islemde, setIslemde] = useState(null);

  const yukle = () => {
    setYukleniyor(true);
    setHata('');
    paketService
      .list()
      .then(setPaketler)
      .catch((e) => setHata(apiHata(e), { sessiz: true }))
      .finally(() => setYukleniyor(false));
  };

  useEffect(yukle, []);

  const aktifDegistir = async (p) => {
    setIslemde(p.id);
    try {
      await paketService.aktifGuncelle(p.id, !p.aktif);
      toast.basari(p.aktif ? 'Paket pasife alındı; yeni işletmelere atanamaz.' : 'Paket aktif edildi.');
      yukle();
    } catch (e) {
      setHata(apiHata(e));
    } finally {
      setIslemde(null);
    }
  };

  return (
    <div>
      <PageHeader kicker="Platform" baslik="Paketler" sade />
      <Hata mesaj={hata} onTekrar={yukle} />

      <Card className="gap-3.5">
        <div className="flex flex-wrap items-center gap-2.5">
          <h4 className="text-[22px]">Tanımlı paketler</h4>
          <Button variant="primary" className="ml-auto" onClick={() => navigate('/paketler/yeni')}>
            <Plus size={16} strokeWidth={1.5} />
            <span>Yeni paket</span>
          </Button>
        </div>
        <p className="m-0 -mt-1.5 text-[13px] text-ink/55">
          Paket, bir işletmenin hangi menüleri kullanabileceğini ve en fazla kaç aktif kullanıcısı olabileceğini belirler.
          Panel, takvim, rezervasyon, rapor ve personel her pakette açıktır.
        </p>

        {yukleniyor ? (
          <Yukleniyor />
        ) : (
          <Table kart>
            <thead>
              <tr>
                <Th>Paket</Th>
                <Th>Açık menüler</Th>
                <Th>Kullanıcı limiti</Th>
                <Th>Saha limiti</Th>
                <Th>İşletme</Th>
                <Th>Durum</Th>
                <Th />
              </tr>
            </thead>
            <tbody>
              {paketler.length === 0 ? (
                <Bos colSpan={7}>Paket bulunamadı.</Bos>
              ) : (
                paketler.map((p) => {
                  const acik = TUM_MODULLER.filter((m) => p.moduller.includes(m));
                  return (
                    <Tr key={p.id}>
                      <Td tam className="font-semibold sm:font-normal">{p.ad}</Td>
                      <Td etiket="Açık menüler">
                        {acik.length === 0 ? (
                          <span className="text-ink/55">Yalnızca çekirdek ekranlar</span>
                        ) : acik.length === TUM_MODULLER.length ? (
                          <Tag tone="accent">Tüm menüler</Tag>
                        ) : (
                          <div className="flex flex-wrap gap-1">
                            {acik.map((m) => (
                              <Tag key={m} tone="neutral">{MODUL_LABEL[m]}</Tag>
                            ))}
                          </div>
                        )}
                      </Td>
                      <Td etiket="Kullanıcı limiti" className="whitespace-nowrap">{p.kullaniciLimiti ?? 'Sınırsız'}</Td>
                      <Td etiket="Saha limiti" className="whitespace-nowrap">{p.sahaLimiti ?? 'Sınırsız'}</Td>
                      <Td etiket="İşletme" className="whitespace-nowrap tabular-nums">{p.isletmeSayisi}</Td>
                      <Td etiket="Durum">
                        <Tag tone={p.aktif ? 'accent' : 'outline'}>{p.aktif ? 'Aktif' : 'Pasif'}</Tag>
                      </Td>
                      <Td tam className="whitespace-nowrap text-right">
                        <Button variant="cerceve" size="sm" onClick={() => navigate('/paketler/' + p.id)}>
                          <Settings size={14} strokeWidth={1.5} />
                          <span>Düzenle</span>
                        </Button>
                        <Button
                          variant={p.aktif ? 'cerceveHata' : 'cerceve'}
                          size="sm"
                          className="ml-1"
                          disabled={islemde === p.id}
                          onClick={() => aktifDegistir(p)}
                        >
                          {p.aktif ? <PowerOff size={14} strokeWidth={1.5} /> : <Power size={14} strokeWidth={1.5} />}
                          <span>{p.aktif ? 'Pasife al' : 'Aktif et'}</span>
                        </Button>
                      </Td>
                    </Tr>
                  );
                })
              )}
            </tbody>
          </Table>
        )}
      </Card>
    </div>
  );
}
