import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import AppLayout from '@/components/AppLayout';
import { useAuth } from '@/context/AuthContext';

import LoginPage from '@/pages/LoginPage';
import SifreDegistirPage from '@/pages/SifreDegistirPage';
import DashboardPage from '@/pages/DashboardPage';
import TakvimPage from '@/pages/TakvimPage';
import RezervasyonYeniPage from '@/pages/RezervasyonYeniPage';
import RezervasyonDetayPage from '@/pages/RezervasyonDetayPage';
import OgrenciListePage from '@/pages/OgrenciListePage';
import OgrenciKayitPage from '@/pages/OgrenciKayitPage';
import OgrenciDetayPage from '@/pages/OgrenciDetayPage';
import GrupListePage from '@/pages/GrupListePage';
import GrupKayitPage from '@/pages/GrupKayitPage';
import GrupDetayPage from '@/pages/GrupDetayPage';
import TransferListePage from '@/pages/TransferListePage';
import YoklamaPage from '@/pages/YoklamaPage';
import SahaListePage from '@/pages/SahaListePage';
import SahaKayitPage from '@/pages/SahaKayitPage';
import SahaDetayPage from '@/pages/SahaDetayPage';
import UrunListePage from '@/pages/UrunListePage';
import UrunKayitPage from '@/pages/UrunKayitPage';
import UrunDetayPage from '@/pages/UrunDetayPage';
import EnvanterListePage from '@/pages/EnvanterListePage';
import EnvanterKayitPage from '@/pages/EnvanterKayitPage';
import EnvanterDetayPage from '@/pages/EnvanterDetayPage';
import EnvanterTurKayitPage from '@/pages/EnvanterTurKayitPage';
import EnvanterTurDetayPage from '@/pages/EnvanterTurDetayPage';
import EnvanterSetKayitPage from '@/pages/EnvanterSetKayitPage';
import EnvanterSetDetayPage from '@/pages/EnvanterSetDetayPage';
import HesapListePage from '@/pages/HesapListePage';
import HesapKayitPage from '@/pages/HesapKayitPage';
import HesapDetayPage from '@/pages/HesapDetayPage';
import RaporPage from '@/pages/RaporPage';
import AboneListePage from '@/pages/AboneListePage';
import AboneKayitPage from '@/pages/AboneKayitPage';
import AboneDetayPage from '@/pages/AboneDetayPage';
import PersonelListePage from '@/pages/PersonelListePage';
import PersonelKayitPage from '@/pages/PersonelKayitPage';
import PersonelDuzenlePage from '@/pages/PersonelDuzenlePage';
import IsletmeListePage from '@/pages/IsletmeListePage';
import IsletmeKayitPage from '@/pages/IsletmeKayitPage';
import IsletmeDetayPage from '@/pages/IsletmeDetayPage';
import PaketListePage from '@/pages/PaketListePage';
import PaketFormPage from '@/pages/PaketFormPage';

function KorumaliAlan({ children }) {
  const { girisli, isSuperAdmin } = useAuth();
  const { pathname } = useLocation();
  if (!girisli) return <Navigate to="/giris" replace />;
  // Süper admin işletme verisine bağlı değildir; yalnızca /isletmeler altındaki sayfaları kullanır
  if (isSuperAdmin && !pathname.startsWith('/isletmeler') && !pathname.startsWith('/paketler') && pathname !== '/sifre-degistir') return <Navigate to="/isletmeler" replace />;
  return children;
}

/** Bir menü modülü (ör. "OGRENCI") ya da admin yetkisi gerektiren rotaları korur. */
function YetkiliRota({ modul, sadeceAdmin, sadeceSuperAdmin, children }) {
  const { isAdmin, isSuperAdmin, yetkiVar } = useAuth();
  const yetkili = sadeceSuperAdmin ? isSuperAdmin : sadeceAdmin ? isAdmin : yetkiVar(modul);
  return yetkili ? children : <Navigate to="/panel" replace />;
}

export default function App() {
  const { girisli } = useAuth();

  return (
    <Routes>
      <Route path="/giris" element={girisli ? <Navigate to="/panel" replace /> : <LoginPage />} />

      <Route
        element={
          <KorumaliAlan>
            <AppLayout />
          </KorumaliAlan>
        }
      >
        <Route path="/panel" element={<DashboardPage />} />
        <Route path="/hesaplar" element={<YetkiliRota modul="HESAP"><HesapListePage /></YetkiliRota>} />
        <Route path="/hesaplar/yeni" element={<YetkiliRota modul="HESAP"><HesapKayitPage /></YetkiliRota>} />
        <Route path="/hesaplar/:id" element={<YetkiliRota modul="HESAP"><HesapDetayPage /></YetkiliRota>} />
        <Route path="/sifre-degistir" element={<SifreDegistirPage />} />
        <Route path="/takvim" element={<TakvimPage />} />
        <Route path="/rezervasyon/yeni" element={<RezervasyonYeniPage />} />
        <Route path="/rezervasyon/:id" element={<RezervasyonDetayPage />} />

        <Route
          path="/ogrenciler"
          element={<YetkiliRota modul="OGRENCI"><OgrenciListePage /></YetkiliRota>}
        />
        <Route
          path="/ogrenciler/yeni"
          element={<YetkiliRota modul="OGRENCI"><OgrenciKayitPage /></YetkiliRota>}
        />
        <Route
          path="/ogrenciler/:id"
          element={<YetkiliRota modul="OGRENCI"><OgrenciDetayPage /></YetkiliRota>}
        />

        <Route
          path="/gruplar"
          element={<YetkiliRota modul="GRUP"><GrupListePage /></YetkiliRota>}
        />
        <Route
          path="/gruplar/yeni"
          element={<YetkiliRota modul="GRUP"><GrupKayitPage /></YetkiliRota>}
        />
        <Route
          path="/gruplar/:id"
          element={<YetkiliRota modul="GRUP"><GrupDetayPage /></YetkiliRota>}
        />

        <Route
          path="/yoklama"
          element={<YetkiliRota modul="YOKLAMA"><YoklamaPage /></YetkiliRota>}
        />

        <Route
          path="/sahalar"
          element={<YetkiliRota modul="SAHA"><SahaListePage /></YetkiliRota>}
        />
        <Route
          path="/sahalar/yeni"
          element={<YetkiliRota modul="SAHA"><SahaKayitPage /></YetkiliRota>}
        />
        <Route
          path="/sahalar/:id"
          element={<YetkiliRota modul="SAHA"><SahaDetayPage /></YetkiliRota>}
        />

        <Route
          path="/urunler"
          element={<YetkiliRota modul="URUN"><UrunListePage /></YetkiliRota>}
        />
        <Route
          path="/urunler/yeni"
          element={<YetkiliRota modul="URUN"><UrunKayitPage /></YetkiliRota>}
        />
        <Route
          path="/urunler/:id"
          element={<YetkiliRota modul="URUN"><UrunDetayPage /></YetkiliRota>}
        />

        <Route
          path="/envanter"
          element={<YetkiliRota modul="ENVANTER"><EnvanterListePage /></YetkiliRota>}
        />
        <Route
          path="/envanter/yeni"
          element={<YetkiliRota modul="ENVANTER"><EnvanterKayitPage /></YetkiliRota>}
        />
        <Route
          path="/envanter/tur/yeni"
          element={<YetkiliRota modul="ENVANTER"><EnvanterTurKayitPage /></YetkiliRota>}
        />
        <Route
          path="/envanter/tur/:id"
          element={<YetkiliRota modul="ENVANTER"><EnvanterTurDetayPage /></YetkiliRota>}
        />
        <Route
          path="/envanter/set/yeni"
          element={<YetkiliRota modul="ENVANTER"><EnvanterSetKayitPage /></YetkiliRota>}
        />
        <Route
          path="/envanter/set/:id"
          element={<YetkiliRota modul="ENVANTER"><EnvanterSetDetayPage /></YetkiliRota>}
        />
        <Route
          path="/envanter/:id"
          element={<YetkiliRota modul="ENVANTER"><EnvanterDetayPage /></YetkiliRota>}
        />

        <Route path="/paketler" element={<YetkiliRota sadeceSuperAdmin><PaketListePage /></YetkiliRota>} />
        <Route path="/paketler/yeni" element={<YetkiliRota sadeceSuperAdmin><PaketFormPage /></YetkiliRota>} />
        <Route path="/paketler/:id" element={<YetkiliRota sadeceSuperAdmin><PaketFormPage /></YetkiliRota>} />
        <Route
          path="/isletmeler"
          element={<YetkiliRota sadeceSuperAdmin><IsletmeListePage /></YetkiliRota>}
        />
        <Route
          path="/isletmeler/yeni"
          element={<YetkiliRota sadeceSuperAdmin><IsletmeKayitPage /></YetkiliRota>}
        />
        <Route
          path="/isletmeler/:id"
          element={<YetkiliRota sadeceSuperAdmin><IsletmeDetayPage /></YetkiliRota>}
        />

        <Route
          path="/transferler"
          element={<YetkiliRota modul="TRANSFER"><TransferListePage /></YetkiliRota>}
        />
        <Route path="/aboneler" element={<YetkiliRota modul="ABONELIK"><AboneListePage /></YetkiliRota>} />
        <Route path="/aboneler/yeni" element={<YetkiliRota modul="ABONELIK"><AboneKayitPage /></YetkiliRota>} />
        <Route path="/aboneler/:id" element={<YetkiliRota modul="ABONELIK"><AboneDetayPage /></YetkiliRota>} />
        <Route
          path="/raporlar"
          element={<YetkiliRota sadeceAdmin><RaporPage /></YetkiliRota>}
        />
        <Route
          path="/personel"
          element={<YetkiliRota sadeceAdmin><PersonelListePage /></YetkiliRota>}
        />
        <Route
          path="/personel/yeni"
          element={<YetkiliRota sadeceAdmin><PersonelKayitPage /></YetkiliRota>}
        />
        <Route
          path="/personel/:id"
          element={<YetkiliRota sadeceAdmin><PersonelDuzenlePage /></YetkiliRota>}
        />
      </Route>

      <Route path="*" element={<Navigate to={girisli ? '/panel' : '/giris'} replace />} />
    </Routes>
  );
}
