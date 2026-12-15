import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { authService } from '@/services';
import { tokenStore } from '@/lib/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [kullanici, setKullanici] = useState(() => tokenStore.user());
  const [girisli, setGirisli] = useState(() => Boolean(tokenStore.access()));
  const [yukleniyor, setYukleniyor] = useState(() => Boolean(tokenStore.access()));

  useEffect(() => {
    if (!tokenStore.access()) {
      setYukleniyor(false);
      return;
    }
    authService
      .me()
      .then((me) => {
        tokenStore.set(null, me);
        setKullanici(me);
      })
      .catch(() => {})
      .finally(() => setYukleniyor(false));
  }, []);

  // Tarayıcı açıkken dakikada bir "buradayım" sinyali; sinyali kesilen oturum giriş geçmişinde "tarayıcı kapatıldı" görünür
  useEffect(() => {
    if (!girisli) return undefined;
    const sinyal = () => {
      if (document.visibilityState === 'visible') authService.aktif();
    };
    sinyal();
    const zamanlayici = setInterval(sinyal, 60_000);
    document.addEventListener('visibilitychange', sinyal);
    return () => {
      clearInterval(zamanlayici);
      document.removeEventListener('visibilitychange', sinyal);
    };
  }, [girisli]);

  const login = useCallback(async (kullaniciAdi, sifre) => {
    const token = await authService.login(kullaniciAdi, sifre);
    tokenStore.set(token);
    const me = await authService.me();
    tokenStore.set(null, me);
    setKullanici(me);
    setGirisli(true);
    return token;
  }, []);

  const logout = useCallback(async () => {
    await authService.logout();
    tokenStore.clear();
    setKullanici(null);
    setGirisli(false);
  }, []);

  const isAdmin = kullanici?.rol === 'ADMIN';
  const isSuperAdmin = kullanici?.rol === 'SUPER_ADMIN';
  const yetkiVar = useCallback(
    // Admin için me.yetkiler paketin tüm modüllerini, personel için paketle kesişen yetkilerini içerir
    (modul) => Boolean(kullanici?.yetkiler?.includes(modul)),
    [kullanici],
  );

  const value = useMemo(
    () => ({ kullanici, girisli, yukleniyor, isAdmin, isSuperAdmin, yetkiVar, login, logout }),
    [kullanici, girisli, yukleniyor, isAdmin, isSuperAdmin, yetkiVar, login, logout],
  );
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth, AuthProvider içinde kullanılmalıdır');
  return ctx;
}
