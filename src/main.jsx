import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import { Browser } from '@capacitor/browser';
import { Capacitor } from '@capacitor/core';
import {
  ArrowUpRight, Bell, ChevronRight, FileText, ShieldCheck, CircleHelp,
  UserRound, Home, LayoutGrid, UserRoundCog, LockKeyhole, Download,
  CalendarDays, Landmark, LogOut, ExternalLink, Menu, X, Info
} from 'lucide-react';
import './style.css';

const PORTAL_URL = 'https://spgatm.ugat.mil.my/';
const ATM_LOGO_URL = 'https://spgatm.ugat.mil.my/Public/images/Logo-ATM.png';

function AtmLogo({ className = '' }) {
  const [failed, setFailed] = useState(false);
  return (
    <span className={`atm-logo ${className}`} aria-label="Logo Angkatan Tentera Malaysia">
      {!failed ? (
        <img src={ATM_LOGO_URL} alt="Logo rasmi Angkatan Tentera Malaysia" onError={() => setFailed(true)} />
      ) : (
        <span className="logo-fallback">ATM</span>
      )}
    </span>
  );
}

function App() {
  const [activeTab, setActiveTab] = useState('home');
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState('');

  async function openPortal() {
    if (busy) return;
    setBusy(true);
    setNotice('');
    try {
      if (Capacitor.isNativePlatform()) {
        await Browser.open({ url: PORTAL_URL, presentationStyle: 'fullscreen' });
      } else {
        window.open(PORTAL_URL, '_blank', 'noopener,noreferrer');
      }
    } catch {
      setNotice('Portal tidak dapat dibuka sekarang. Sila cuba lagi.');
    } finally {
      setBusy(false);
    }
  }

  function openService(label) {
    setNotice(`Membuka portal rasmi untuk ${label}…`);
    openPortal();
  }

  const navItems = [
    { id: 'home', label: 'Utama', icon: Home },
    { id: 'services', label: 'Perkhidmatan', icon: LayoutGrid },
    { id: 'account', label: 'Akaun', icon: UserRound }
  ];

  return (
    <main className="app-shell">
      <header className="topbar">
        <div className="brand">
          <AtmLogo />
          <span className="brand-text">
            <small>ANGKATAN TENTERA MALAYSIA</small>
            <b>SPGATM</b>
          </span>
        </div>
        <button className="icon-button notification-button" onClick={openPortal} aria-label="Buka portal rasmi">
          <Bell size={19} />
          <i />
        </button>
      </header>

      {activeTab === 'home' && (
        <>
          <section className="hero">
            <div className="hero-pattern pattern-a" />
            <div className="hero-pattern pattern-b" />
            <div className="hero-content">
              <div className="hero-kicker"><span /> SISTEM PENYATA GAJI</div>
              <div className="hero-heading-row">
                <div>
                  <p className="eyebrow">SELAMAT DATANG</p>
                  <h1>Urusan gaji,<br /><em>lebih mudah.</em></h1>
                </div>
                <AtmLogo className="hero-crest" />
              </div>
              <p className="hero-description">Akses penyata gaji dan penyata pendapatan Angkatan Tentera Malaysia melalui sistem rasmi.</p>
              <button className="primary-action" onClick={openPortal} disabled={busy}>
                <span>{busy ? 'Sedang membuka portal…' : 'Log masuk ke SPGATM'}</span>
                <span className="action-icon"><ArrowUpRight size={18} /></span>
              </button>
              <div className="secure-caption"><ShieldCheck size={14} /> Pengesahan melalui portal rasmi UGAT</div>
            </div>
            <div className="hero-watermark">SPG</div>
          </section>

          <section className="quick-section">
            <div className="section-heading">
              <div><span className="section-kicker">AKSES PANTAS</span><h2>Perkhidmatan utama</h2></div>
              <span className="section-count">01 <i /> 02</span>
            </div>
            <div className="service-grid">
              <button className="service-tile" onClick={() => openService('Penyata Gaji')}>
                <span className="tile-icon green"><FileText size={22} /></span>
                <span className="tile-title">Penyata Gaji</span>
                <span className="tile-description">Semak penyata bulanan</span>
                <span className="tile-footer">Lihat perkhidmatan <ChevronRight size={15} /></span>
              </button>
              <button className="service-tile" onClick={() => openService('Borang EC')}>
                <span className="tile-icon gold"><CalendarDays size={22} /></span>
                <span className="tile-title">Borang EC</span>
                <span className="tile-description">Penyata pendapatan tahunan</span>
                <span className="tile-footer">Lihat perkhidmatan <ChevronRight size={15} /></span>
              </button>
            </div>
          </section>

          <section className="info-strip">
            <span className="info-icon"><LockKeyhole size={17} /></span>
            <div><b>Akses yang lebih selamat</b><p>Log masuk dan data peribadi dikendalikan oleh portal rasmi SPGATM.</p></div>
            <ShieldCheck className="info-check" size={18} />
          </section>
        </>
      )}

      {activeTab === 'services' && (
        <section className="page-section">
          <div className="page-intro">
            <span className="section-kicker">KEMUDAHAN SPGATM</span>
            <h1>Perkhidmatan</h1>
            <p>Pilih perkhidmatan untuk meneruskan urusan melalui portal rasmi.</p>
          </div>
          <button className="service-row" onClick={() => openService('Penyata Gaji')}>
            <span className="row-icon green"><FileText size={21} /></span>
            <span className="row-copy"><b>Penyata Gaji</b><small>Paparan rekod gaji dan muat turun PDF</small></span>
            <ChevronRight size={19} />
          </button>
          <button className="service-row" onClick={() => openService('Borang EC')}>
            <span className="row-icon gold"><Download size={21} /></span>
            <span className="row-copy"><b>Borang EC</b><small>Penyata pendapatan tahunan dan PDF</small></span>
            <ChevronRight size={19} />
          </button>
          <button className="service-row" onClick={openPortal}>
            <span className="row-icon blue"><CircleHelp size={21} /></span>
            <span className="row-copy"><b>Bantuan & panduan</b><small>Rujuk maklumat dalam portal rasmi</small></span>
            <ExternalLink size={17} />
          </button>
          <div className="portal-reminder"><ShieldCheck size={17} /><span>Semua urusan akaun dan dokumen diproses oleh sistem rasmi UGAT.</span></div>
        </section>
      )}

      {activeTab === 'account' && (
        <section className="page-section">
          <div className="page-intro">
            <span className="section-kicker">PENGURUSAN PENGGUNA</span>
            <h1>Akaun</h1>
            <p>Urus maklumat akaun melalui sistem rasmi SPGATM.</p>
          </div>
          <div className="account-card">
            <span className="account-avatar"><UserRound size={25} /></span>
            <div><b>Akaun SPGATM</b><small>Log masuk diperlukan untuk melihat profil</small></div>
            <ShieldCheck size={19} />
          </div>
          <button className="service-row" onClick={openPortal}>
            <span className="row-icon green"><UserRoundCog size={21} /></span>
            <span className="row-copy"><b>Tukar Maklumat</b><small>Buka tetapan akaun dalam portal</small></span>
            <ChevronRight size={19} />
          </button>
          <div className="unavailable-card">
            <div className="unavailable-heading"><Info size={17} /><b>Fungsi akaun tertentu belum tersedia</b></div>
            <p>Penukaran kata laluan, emel, gambar dan frasa keselamatan serta soalan keselamatan dilaporkan tidak berfungsi pada portal ketika semakan dibuat.</p>
          </div>
          <button className="logout-action" onClick={openPortal}><LogOut size={17} /> Log masuk / log keluar melalui portal rasmi</button>
        </section>
      )}

      <footer className="app-footer">
        <AtmLogo className="footer-logo" />
        <div><b>SPGATM</b><span>UNIT GAJI ANGKATAN TENTERA MALAYSIA</span></div>
      </footer>

      <nav className="bottom-nav" aria-label="Navigasi utama">
        {navItems.map(({ id, label, icon: Icon }) => (
          <button key={id} className={activeTab === id ? 'nav-item active' : 'nav-item'} onClick={() => { setActiveTab(id); setNotice(''); }}>
            <span className="nav-icon"><Icon size={19} strokeWidth={activeTab === id ? 2.4 : 1.8} /></span>
            <span>{label}</span>
          </button>
        ))}
      </nav>

      {notice && <div className="toast" role="status">{notice}</div>}
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
