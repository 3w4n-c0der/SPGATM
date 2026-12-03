import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import { Browser } from '@capacitor/browser';
import { Capacitor } from '@capacitor/core';
import {
  ArrowUpRight, ChevronRight, FileText, ShieldCheck, CircleHelp,
  UserRound, Menu, X, LockKeyhole, ExternalLink
} from 'lucide-react';
import './style.css';

const PORTAL_URL = 'https://spgatm.ugat.mil.my/';

function App() {
  const [menuOpen, setMenuOpen] = useState(false);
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

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand" href="#home" aria-label="SPGATM utama">
          <span className="crest"><span>ATM</span></span>
          <span className="brand-text"><small>UNIT GAJI ANGKATAN TENTERA</small><b>SPGATM</b></span>
        </a>
        <button className="menu-toggle" onClick={() => setMenuOpen(!menuOpen)} aria-label="Buka menu">
          {menuOpen ? <X size={21}/> : <Menu size={21}/>}
        </button>
        <span className="official"><i/> Portal rasmi</span>
      </header>

      {menuOpen && <nav className="mobile-menu">
        <a href="#services" onClick={() => setMenuOpen(false)}>Perkhidmatan</a>
        <a href="#security" onClick={() => setMenuOpen(false)}>Keselamatan</a>
        <button onClick={openPortal}>Log masuk <ArrowUpRight size={16}/></button>
      </nav>}

      <section className="hero" id="home">
        <div className="hero-orbit orbit-one"/><div className="hero-orbit orbit-two"/>
        <div className="hero-content">
          <div className="hero-label"><span/> SISTEM PENYATA GAJI</div>
          <h1>Urus penyata gaji<br/><em>anda dengan mudah.</em></h1>
          <p>Akses perkhidmatan Penyata Gaji Angkatan Tentera Malaysia melalui aplikasi mudah alih SPGATM.</p>
          <button className="primary-action" onClick={openPortal} disabled={busy}>
            {busy ? 'Sedang membuka portal…' : 'Log masuk ke SPGATM'}
            <span><ArrowUpRight size={19}/></span>
          </button>
          <div className="secure-caption"><ShieldCheck size={15}/> Pengesahan melalui portal rasmi UGAT</div>
        </div>
        <div className="hero-watermark" aria-hidden="true">SPG</div>
      </section>

      <section className="services" id="services">
        <div className="section-head">
          <div><small>PERKHIDMATAN</small><h2>Akses pantas</h2></div>
          <span className="section-index">01 <i/> 03</span>
        </div>
        <button className="service-card" onClick={openPortal}>
          <span className="service-icon green"><FileText size={21}/></span>
          <span className="service-copy"><b>Penyata gaji</b><small>Lihat dan semak penyata gaji anda</small></span>
          <ChevronRight className="service-chevron" size={20}/>
        </button>
        <button className="service-card" onClick={openPortal}>
          <span className="service-icon gold"><UserRound size={21}/></span>
          <span className="service-copy"><b>Maklumat akaun</b><small>Akses maklumat melalui sistem rasmi</small></span>
          <ChevronRight className="service-chevron" size={20}/>
        </button>
        <a className="service-card" href={PORTAL_URL} target="_blank" rel="noreferrer">
          <span className="service-icon blue"><CircleHelp size={21}/></span>
          <span className="service-copy"><b>Bantuan & panduan</b><small>Layari portal untuk maklumat lanjut</small></span>
          <ExternalLink className="service-chevron" size={17}/>
        </a>
      </section>

      <section className="security-note" id="security">
        <span className="note-icon"><LockKeyhole size={17}/></span>
        <div><b>Keselamatan akaun anda</b><p>Aplikasi ini tidak menyimpan kata laluan. Log masuk dan pengesahan dikendalikan oleh laman rasmi SPGATM.</p></div>
      </section>

      {notice && <div className="toast" role="status">{notice}</div>}
      <footer><b>SPGATM</b><span>UNIT GAJI ANGKATAN TENTERA MALAYSIA</span></footer>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
