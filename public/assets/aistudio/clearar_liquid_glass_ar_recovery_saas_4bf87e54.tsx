import React, { useState, useEffect, useMemo, useCallback, useRef } from 'react';
import {
  LayoutDashboard,
  FileText,
  Send,
  CreditCard,
  BookOpen,
  Settings,
  Plus,
  Upload,
  Download,
  Trash2,
  Edit3,
  Copy,
  Mail,
  CheckCircle2,
  AlertTriangle,
  Clock,
  DollarSign,
  TrendingUp,
  Search,
  ChevronRight,
  ChevronDown,
  ExternalLink,
  Printer,
  ShieldCheck,
  Menu,
  X,
  Phone,
  MessageSquare,
  Check,
  Lock,
  Activity,
  FileSpreadsheet,
  Sun,
  Moon,
  ArrowUpRight,
  Scale,
  Sparkles,
  FileDown,
  Globe,
  BarChart3,
  Bookmark,
  Maximize2,
  FileCode,
  SlidersHorizontal,
} from 'lucide-react';

// ============================================================================
// CONSTANTS, STORAGE KEYS & INITIAL DATA
// ============================================================================
const STORAGE_KEY = 'clearar_private_state_v3';
const ANALYTICS_KEY = 'clearar_private_analytics_v3';
const THEME_KEY = 'clearar_theme_v3';
const LANG_KEY = 'clearar_lang_v3';
const REPORTS_KEY = 'clearar_saved_reports_v3';
const CHAT_KEY = 'clearar_analyst_chat_v3';
const GLASS_KEY = 'clearar_glass_intensity_v4';
const MOTION_KEY = 'clearar_reduced_motion_v4';
const DEFAULT_REF_DATE = '2026-12-19';

const CURRENCIES = {
  USD: { symbol: '$', label: 'USD ($)', code: 'USD' },
  EUR: { symbol: '€', label: 'EUR (€)', code: 'EUR' },
  GBP: { symbol: '£', label: 'GBP (£)', code: 'GBP' },
  INR: { symbol: '₹', label: 'INR (₹)', code: 'INR' },
  AED: { symbol: 'د.إ', label: 'AED (د.إ)', code: 'AED' },
  JPY: { symbol: '¥', label: 'JPY (¥)', code: 'JPY' },
  CAD: { symbol: 'CA$', label: 'CAD ($)', code: 'CAD' },
  AUD: { symbol: 'A$', label: 'AUD ($)', code: 'AUD' },
};

const GLASS_PRESETS = {
  crisp: { label: 'Crisp', blur: '14px', brightLight: '1.03', brightDark: '1.06', alphaLight: '0.78', alphaDark: '0.58', specTop: '0.88' },
  balanced: { label: 'Balanced', blur: '24px', brightLight: '1.05', brightDark: '1.08', alphaLight: '0.66', alphaDark: '0.46', specTop: '0.94' },
  ultra: { label: 'Ultra Frosted', blur: '38px', brightLight: '1.08', brightDark: '1.12', alphaLight: '0.54', alphaDark: '0.36', specTop: '1.0' },
};

const RECOVERY_WEIGHTS = {
  current: 0.98,
  '1-30': 0.92,
  '31-60': 0.80,
  '61-90': 0.62,
  '90+': 0.40,
};

const BUCKET_META = [
  { key: 'current', hex: '#1F5B6B', bgLight: '#EAF2F5', textLight: '#1F5B6B', bgDark: 'rgba(31,91,107,0.22)', textDark: '#7AC2D4' },
  { key: '1-30', hex: '#9A6510', bgLight: '#FBF3E4', textLight: '#9A6510', bgDark: 'rgba(154,101,16,0.24)', textDark: '#DFC28D' },
  { key: '31-60', hex: '#A84726', bgLight: '#FAEDE8', textLight: '#A84726', bgDark: 'rgba(168,71,38,0.24)', textDark: '#E89275' },
  { key: '61-90', hex: '#8A2230', bgLight: '#F9ECED', textLight: '#8A2230', bgDark: 'rgba(138,34,48,0.28)', textDark: '#EA8C99' },
  { key: '90+', hex: '#63141F', bgLight: '#F4E2E5', textLight: '#63141F', bgDark: 'rgba(99,20,31,0.38)', textDark: '#F29DA8' },
];

const STATUS_OPTIONS = ['Open', 'Partial', 'Escalated', 'Promised', 'Disputed', 'Paid', 'Written Off'];

const PHOTO_URLS = {
  heroDesk: 'https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=1800&q=80',
  previewOffice: 'https://images.unsplash.com/photo-1497366216548-37526070297c?auto=format&fit=crop&w=1200&q=80',
  step1: 'https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=900&q=80',
  step2: 'https://images.unsplash.com/photo-1450101499163-c8848c66ca85?auto=format&fit=crop&w=900&q=80',
  step3: 'https://images.unsplash.com/photo-1507679799987-c73779587ccf?auto=format&fit=crop&w=900&q=80',
  analystBanner: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=1600&q=80',
  studioBanner: 'https://images.unsplash.com/photo-1497366811353-6870744d04b2?auto=format&fit=crop&w=1600&q=80',
  docsBanner: 'https://images.unsplash.com/photo-1497215728101-856f4ea42174?auto=format&fit=crop&w=1600&q=80',
};

// ============================================================================
// UPGRADE 1: 7-LANGUAGE TRANSLATIONS DICTIONARY (WITH RTL SUPPORT FOR ARABIC)
// ============================================================================
const LANGUAGES = [
  { code: 'en', label: 'English', short: 'EN', locale: 'en-US', dir: 'ltr' },
  { code: 'es', label: 'Español', short: 'ES', locale: 'es-ES', dir: 'ltr' },
  { code: 'fr', label: 'Français', short: 'FR', locale: 'fr-FR', dir: 'ltr' },
  { code: 'de', label: 'Deutsch', short: 'DE', locale: 'de-DE', dir: 'ltr' },
  { code: 'hi', label: 'हिन्दी', short: 'HI', locale: 'hi-IN', dir: 'ltr' },
  { code: 'ar', label: 'العربية', short: 'AR', locale: 'ar-AE', dir: 'rtl' },
  { code: 'ja', label: '日本語', short: 'JA', locale: 'ja-JP', dir: 'ltr' },
];

const TRANSLATIONS = {
  en: {
    brandSub: 'Private AR Desk',
    nav: { landing: 'Overview Site', workspace: 'AR Workspace', studio: 'Escalation Studio', analyst: 'AI Analyst & Reports', pricing: 'Pricing', docs: 'Docs & Launch', settings: 'Settings & Security' },
    hero: {
      badge: 'Local-First AR Intelligence · Private by Architecture',
      titleStart: 'Recover what you’ve',
      titleAccent: 'earned.',
      subtitle: 'A private-banking grade accounts receivable workspace running entirely in your browser. Import any CSV, compute statutory late fees, orchestrate 5-stage escalations, and query an in-house AI analyst — with zero cloud uploads.',
      ctaPrimary: 'Launch Recovery Workspace',
      ctaSecondary: 'Calculate Recovery',
      openApp: 'Open Workspace',
    },
    trust: ['100% Browser Persistence', 'Zero Server Uploads', 'RFC-4180 CSV Engine', 'In-House AI Analytics'],
    story: {
      eyebrow: 'Operational Flow',
      title: 'How ClearAR recovers capital.',
      steps: [
        { num: '01', title: 'Ingest & Prioritize', desc: 'Import any QuickBooks, Xero, or Stripe CSV. Automatically rank exposure by overdue balance multiplied by days past due.' },
        { num: '02', title: 'Escalate with Authority', desc: 'Move cleanly from diplomatic check-ins to Executive Warnings and formal HTML demand letters with statutory late-fee math.' },
        { num: '03', title: 'Recover & Audit', desc: 'Query your live ledger with the in-house ClearAR Analyst, export board-ready reports, and keep a complete local audit trail.' },
      ],
    },
    capabilities: { eyebrow: 'Precision Architecture', title: 'Engineered for financial restraint and decisive collections.' },
    roi: { eyebrow: 'ROI Diagnostic', title: 'Honest Recovery Calculator', subtitle: 'Model potential working-capital recovery against the $199 one-time Agency license.', balance: 'Total Overdue Balance', days: 'Average Days Past Due', lift: 'Expected Recovery Lift', apr: 'Annual Late Fee Rate (APR)', projected: 'Projected Cash Recovered', fees: 'Accrued Statutory Late Fees', license: 'Agency One-Time License', net: 'Net Return Potential', ratio: 'Recovery Coverage Ratio', note: 'Assumptions: Simple interest calculated past a 5-day grace period. Operational illustration only; actual outcomes vary.' },
    compare: { eyebrow: 'Neutral Benchmark', title: 'Architectural Comparison', dim: 'Dimension', trad: 'Traditional AR SaaS', sheets: 'Manual Spreadsheets' },
    kpi: { outstanding: 'Total Outstanding', overdue: 'Overdue Balance', fees: 'Accrued Late Fees', dso: 'Weighted DSO', recovery: 'Recovery Estimate', collected: 'Total Collected' },
    buckets: { current: 'Current', '1-30': '1–30 Days', '31-60': '31–60 Days', '61-90': '61–90 Days', '90+': '90+ Days' },
    workspace: { eyebrow: 'Executive Ledger', addInvoice: 'Add Invoice', importCsv: 'Import CSV', template: 'Template', exportCsv: 'Export CSV', agingTitle: 'Aging Risk Breakdown', agingHint: 'Click any segment or card to filter the ledger below.', searchPlaceholder: 'Search client, invoice ID, notes...', clearSample: 'Clear Sample Data', sampleBadge: 'Sample Data · Local Sandbox', sampleDesc: 'Pre-loaded portfolio for demonstration. Import your own CSV or clear anytime.', escalate: 'Escalate', empty: 'No invoices match the current filters.' },
    analyst: {
      eyebrow: 'In-House Intelligence',
      title: 'ClearAR Analyst & Reports',
      subtitle: 'Prompt-based data analytics, risk diagnostics, and board-ready report generation powered by your live workspace ledger.',
      engineLocal: 'Local Verified Math',
      engineAi: 'AI Enhanced (Gemini)',
      privacyLocal: '100% On-Device · Zero data leaves your browser',
      privacyAi: 'Sends aggregated snapshot to Gemini if configured; falls back cleanly to Local Engine',
      placeholder: 'Ask anything about your AR ledger (e.g., "top overdue clients", "90+ day risk", "board report")...',
      send: 'Analyze',
      clearChat: 'Clear Chat',
      studioTitle: 'Report Studio Canvas',
      savedTitle: 'Saved Reports Library',
      exportHtml: 'HTML Report',
      exportMd: 'Markdown',
      exportCsv: 'CSV Extract',
      saveReport: 'Save Report',
      copyReport: 'Copy',
      emptyStudio: 'Run any analytics prompt or click "Open in Studio" on an assistant reply to preview and export a styled executive report.',
      noSaved: 'No saved reports yet.',
      prompts: [
        { cat: 'Analytics', label: 'Executive AR Health & Aging Breakdown', q: 'Give me an executive AR health summary with aging breakdown' },
        { cat: 'Risk', label: 'Top 5 Highest-Risk Delinquent Clients', q: 'List top 5 highest risk delinquent clients ranked by exposure' },
        { cat: 'Forecast', label: '30 / 60 / 90-Day Cash Recovery Forecast', q: 'Generate a 30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: 'Board-Ready Executive Collections Report', q: 'Create a board-ready executive collections report' },
        { cat: 'Actions', label: 'Draft Urgent Escalation Summary', q: 'Draft an escalation summary for the most urgent invoice' },
        { cat: 'Risk', label: 'Late-Fee Accruals & Waiver Scenario', q: 'Show total late fees and a 50% waiver scenario' },
      ],
      drawerTitle: 'ClearAR Analyst',
      expand: 'Open Full Studio',
    },
    pricing: { eyebrow: 'Licensing', title: 'One-time licenses. Zero lock-in.', subtitle: 'Transparent licensing designed to pay for itself on the first recovered invoice.', refundTitle: '14-Day Refund Guarantee', faqTitle: 'Frequently Asked Questions' },
    docs: { eyebrow: 'Documentation', title: 'Onboarding & Launch Kit', formula: 'Statutory Late-Fee Formula', csvSpec: 'RFC-4180 CSV Specification', launchKit: 'Founder Launch Kit' },
    settings: { eyebrow: 'Configuration', title: 'Settings, Security & Data', sender: 'Sender Profile & Legal Details', lateFee: 'Late Fee Policy', payment: 'Payment Provider Links (HTTPS Only)', portability: 'Data Portability & Controls', analytics: 'Live Local Analytics' },
  },
  es: {
    brandSub: 'Escritorio AR Privado',
    nav: { landing: 'Sitio General', workspace: 'Espacio AR', studio: 'Estudio Escalación', analyst: 'Analista IA e Informes', pricing: 'Precios', docs: 'Docs y Lanzamiento', settings: 'Ajustes y Seguridad' },
    hero: {
      badge: 'Inteligencia AR Local · Privada por Arquitectura',
      titleStart: 'Recupere lo que ha',
      titleAccent: 'ganado.',
      subtitle: 'Un espacio de cuentas por cobrar de nivel banca privada ejecutándose en su navegador. Importe CSV, calcule intereses moratorios y consulte un analista IA local sin subir datos.',
      ctaPrimary: 'Abrir Espacio de Recuperación',
      ctaSecondary: 'Calcular Recuperación',
      openApp: 'Abrir Workspace',
    },
    trust: ['100% Persistencia Local', 'Cero Subidas a Servidores', 'Motor CSV RFC-4180', 'Analítica IA Interna'],
    story: {
      eyebrow: 'Flujo Operativo',
      title: 'Cómo ClearAR recupera capital.',
      steps: [
        { num: '01', title: 'Ingestar y Priorizar', desc: 'Importe CSV de QuickBooks, Xero o Stripe y ordene automáticamente por saldo vencido × días de atraso.' },
        { num: '02', title: 'Escalar con Autoridad', desc: 'Pase de recordatorios diplomáticos a cartas formales de demanda en HTML con cálculo legal de recargos.' },
        { num: '03', title: 'Recuperar y Auditar', desc: 'Consulte su libro mayor en vivo con el Analista IA y exporte informes ejecutivos listos para junta.' },
      ],
    },
    capabilities: { eyebrow: 'Arquitectura de Precisión', title: 'Diseñado para control financiero y cobros decisivos.' },
    roi: { eyebrow: 'Diagnóstico ROI', title: 'Calculadora Honesta de Recuperación', subtitle: 'Modele el retorno frente a la licencia única Agency de $199.', balance: 'Saldo Total Vencido', days: 'Días Promedio de Atraso', lift: 'Mejora de Recuperación Esperada', apr: 'Tasa Anual de Mora (APR)', projected: 'Efectivo Proyectado Recuperado', fees: 'Recargos Moratorios Acumulados', license: 'Licencia Única Agency', net: 'Retorno Neto Potencial', ratio: 'Índice de Cobertura', note: 'Supuestos: Interés simple tras 5 días de gracia. Ilustración operativa.' },
    compare: { eyebrow: 'Comparativa Neutral', title: 'Comparación Arquitectónica', dim: 'Dimensión', trad: 'SaaS AR Tradicional', sheets: 'Hojas de Cálculo' },
    kpi: { outstanding: 'Total Pendiente', overdue: 'Saldo Vencido', fees: 'Recargos Acumulados', dso: 'DSO Ponderado', recovery: 'Recuperación Est.', collected: 'Total Cobrado' },
    buckets: { current: 'Vigente', '1-30': '1–30 Días', '31-60': '31–60 Días', '61-90': '61–90 Días', '90+': '90+ Días' },
    workspace: { eyebrow: 'Libro Ejecutivo', addInvoice: 'Añadir Factura', importCsv: 'Importar CSV', template: 'Plantilla', exportCsv: 'Exportar CSV', agingTitle: 'Desglose por Antigüedad', agingHint: 'Haga clic en cualquier segmento para filtrar.', searchPlaceholder: 'Buscar cliente, ID, notas...', clearSample: 'Borrar Datos de Muestra', sampleBadge: 'Datos de Muestra · Sandbox Local', sampleDesc: 'Cartera precargada de demostración.', escalate: 'Escalar', empty: 'Ninguna factura coincide con los filtros.' },
    analyst: {
      eyebrow: 'Inteligencia Interna',
      title: 'Analista IA e Informes',
      subtitle: 'Analítica mediante prompts, diagnóstico de riesgo e informes ejecutivos conectados a su libro en vivo.',
      engineLocal: 'Matemática Local Verificada',
      engineAi: 'IA Mejorada (Gemini)',
      privacyLocal: '100% en Dispositivo · Cero datos salen del navegador',
      privacyAi: 'Envía resumen agregado a Gemini si está configurado; vuelve al motor local si falla',
      placeholder: 'Pregunte sobre sus cuentas por cobrar (ej. "principales clientes morosos", "informe ejecutivo")...',
      send: 'Analizar',
      clearChat: 'Limpiar Chat',
      studioTitle: 'Lienzo de Informes',
      savedTitle: 'Informes Guardados',
      exportHtml: 'Informe HTML',
      exportMd: 'Markdown',
      exportCsv: 'CSV',
      saveReport: 'Guardar',
      copyReport: 'Copiar',
      emptyStudio: 'Ejecute un prompt para previsualizar y exportar un informe ejecutivo.',
      noSaved: 'Aún no hay informes guardados.',
      prompts: [
        { cat: 'Analytics', label: 'Salud AR y Desglose por Antigüedad', q: 'executive AR health summary aging breakdown' },
        { cat: 'Risk', label: 'Top 5 Clientes de Mayor Riesgo', q: 'top 5 highest risk delinquent clients' },
        { cat: 'Forecast', label: 'Pronóstico de Cobro 30/60/90 Días', q: '30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: 'Informe Ejecutivo para Junta', q: 'board-ready executive collections report' },
        { cat: 'Actions', label: 'Resumen de Escalación Urgente', q: 'draft escalation summary for most urgent invoice' },
        { cat: 'Risk', label: 'Recargos por Mora y Escenario', q: 'total late fees waiver scenario' },
      ],
      drawerTitle: 'Analista ClearAR',
      expand: 'Abrir Estudio Completo',
    },
    pricing: { eyebrow: 'Licencias', title: 'Pago único. Sin permanencia.', subtitle: 'Licencias transparentes que se pagan con la primera factura recuperada.', refundTitle: 'Garantía de 14 Días', faqTitle: 'Preguntas Frecuentes' },
    docs: { eyebrow: 'Documentación', title: 'Guía y Kit de Lanzamiento', formula: 'Fórmula de Recargo por Mora', csvSpec: 'Especificación CSV RFC-4180', launchKit: 'Kit de Lanzamiento' },
    settings: { eyebrow: 'Configuración', title: 'Ajustes, Seguridad y Datos', sender: 'Perfil del Remitente', lateFee: 'Política de Recargos', payment: 'Enlaces de Pago (Solo HTTPS)', portability: 'Portabilidad de Datos', analytics: 'Analítica Local en Vivo' },
  },
  fr: {
    brandSub: 'Bureau AR Privé',
    nav: { landing: 'Site Aperçu', workspace: 'Espace AR', studio: 'Studio Escalade', analyst: 'Analyste IA & Rapports', pricing: 'Tarifs', docs: 'Docs & Lancement', settings: 'Paramètres & Sécurité' },
    hero: {
      badge: 'Intelligence AR Locale · Privée par Architecture',
      titleStart: 'Recouvrez ce que vous avez',
      titleAccent: 'gagné.',
      subtitle: 'Un espace de recouvrement B2B de qualité banque privée exécuté localement. Importez vos CSV, calculez les pénalités légales et interrogez notre analyste IA sans envoi vers le cloud.',
      ctaPrimary: 'Ouvrir l’Espace AR',
      ctaSecondary: 'Calculer le Recouvrement',
      openApp: 'Ouvrir',
    },
    trust: ['100% Stockage Navigateur', 'Zéro Upload Serveur', 'Moteur CSV RFC-4180', 'Analytique IA Interne'],
    story: {
      eyebrow: 'Flux Opérationnel',
      title: 'Comment ClearAR recouvre vos créances.',
      steps: [
        { num: '01', title: 'Importer & Prioriser', desc: 'Importez tout CSV comptable et classez automatiquement par exposition × jours de retard.' },
        { num: '02', title: 'Escalader avec Autorité', desc: 'Passez des relances courtoises aux mises en demeure HTML imprimables avec pénalités légales.' },
        { num: '03', title: 'Recouvrer & Auditer', desc: 'Interrogez votre portefeuille en direct avec l’Analyste IA et exportez vos rapports de direction.' },
      ],
    },
    capabilities: { eyebrow: 'Architecture de Précision', title: 'Conçu pour la rigueur financière et le recouvrement décisif.' },
    roi: { eyebrow: 'Diagnostic ROI', title: 'Calculateur de Recouvrement', subtitle: 'Comparez le gain potentiel à la licence unique Agency de 199 $.', balance: 'Solde Total Échu', days: 'Retard Moyen (Jours)', lift: 'Gain de Recouvrement Estimé', apr: 'Taux Annuel de Retard (APR)', projected: 'Trésorerie Récupérée Est.', fees: 'Pénalités de Retard Cumulées', license: 'Licence Unique Agency', net: 'Retour Net Potentiel', ratio: 'Ratio de Couverture', note: 'Hypothèse : intérêt simple après 5 jours de grâce. Illustration opérationnelle.' },
    compare: { eyebrow: 'Référence Neutre', title: 'Comparaison Architecturale', dim: 'Critère', trad: 'SaaS AR Classique', sheets: 'Tableurs Manuels' },
    kpi: { outstanding: 'Total Encours', overdue: 'Montant Échu', fees: 'Pénalités Cumulées', dso: 'DSO Pondéré', recovery: 'Estimation Recouv.', collected: 'Total Encaissé' },
    buckets: { current: 'À échoir', '1-30': '1–30 Jours', '31-60': '31–60 Jours', '61-90': '61–90 Jours', '90+': '90+ Jours' },
    workspace: { eyebrow: 'Grand Livre Exécutif', addInvoice: 'Ajouter Facture', importCsv: 'Importer CSV', template: 'Modèle', exportCsv: 'Exporter CSV', agingTitle: 'Balance Âgée', agingHint: 'Cliquez sur un segment pour filtrer.', searchPlaceholder: 'Rechercher client, ID, notes...', clearSample: 'Effacer Exemples', sampleBadge: 'Données d’exemple · Sandbox Local', sampleDesc: 'Portefeuille de démonstration préchargé.', escalate: 'Escalader', empty: 'Aucune facture ne correspond aux filtres.' },
    analyst: {
      eyebrow: 'Intelligence Interne',
      title: 'Analyste IA & Rapports',
      subtitle: 'Analytique par prompt et génération de rapports connectés à vos données en temps réel.',
      engineLocal: 'Calcul Local Vérifié',
      engineAi: 'IA Améliorée (Gemini)',
      privacyLocal: '100% Local · Aucune donnée transmise',
      privacyAi: 'Envoie un résumé agrégé à Gemini si configuré',
      placeholder: 'Interrogez votre balance âgée (ex. "clients les plus risqués", "rapport exécutif")...',
      send: 'Analyser',
      clearChat: 'Effacer',
      studioTitle: 'Studio de Rapports',
      savedTitle: 'Rapports Sauvegardés',
      exportHtml: 'Rapport HTML',
      exportMd: 'Markdown',
      exportCsv: 'CSV',
      saveReport: 'Enregistrer',
      copyReport: 'Copier',
      emptyStudio: 'Lancez un prompt pour générer un rapport exécutif exportable.',
      noSaved: 'Aucun rapport sauvegardé.',
      prompts: [
        { cat: 'Analytics', label: 'Synthèse Santé AR & Balance Âgée', q: 'executive AR health summary aging breakdown' },
        { cat: 'Risk', label: 'Top 5 Clients à Haut Risque', q: 'top 5 highest risk delinquent clients' },
        { cat: 'Forecast', label: 'Prévision Trésorerie 30/60/90 Jours', q: '30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: 'Rapport Exécutif Conseil', q: 'board-ready executive collections report' },
        { cat: 'Actions', label: 'Synthèse Escalade Urgente', q: 'draft escalation summary for most urgent invoice' },
        { cat: 'Risk', label: 'Pénalités & Scénario de Remise', q: 'total late fees waiver scenario' },
      ],
      drawerTitle: 'Analyste ClearAR',
      expand: 'Ouvrir le Studio',
    },
    pricing: { eyebrow: 'Licences', title: 'Licences uniques. Sans abonnement.', subtitle: 'Conçues pour être rentabilisées dès la première facture recouvrée.', refundTitle: 'Garantie 14 Jours', faqTitle: 'Questions Fréquentes' },
    docs: { eyebrow: 'Documentation', title: 'Guide & Kit de Lancement', formula: 'Formule de Pénalité', csvSpec: 'Spécification CSV RFC-4180', launchKit: 'Kit de Lancement' },
    settings: { eyebrow: 'Configuration', title: 'Paramètres, Sécurité & Données', sender: 'Profil Émetteur', lateFee: 'Politique de Pénalités', payment: 'Liens de Paiement (HTTPS)', portability: 'Portabilité des Données', analytics: 'Analytique Locale' },
  },
  de: {
    brandSub: 'Privater AR-Desk',
    nav: { landing: 'Übersicht', workspace: 'AR-Workspace', studio: 'Eskalations-Studio', analyst: 'KI-Analyst & Berichte', pricing: 'Preise', docs: 'Doku & Launch', settings: 'Einstellungen & Sicherheit' },
    hero: {
      badge: 'Lokale AR-Intelligenz · Privat durch Architektur',
      titleStart: 'Holen Sie zurück, was Sie',
      titleAccent: 'verdient haben.',
      subtitle: 'Ein Debitoren-Workspace auf Private-Banking-Niveau komplett in Ihrem Browser. CSV importieren, Verzugszinsen berechnen und unseren KI-Analysten ohne Cloud-Upload abfragen.',
      ctaPrimary: 'Workspace starten',
      ctaSecondary: 'Rückfluss berechnen',
      openApp: 'Workspace öffnen',
    },
    trust: ['100% Lokal im Browser', 'Kein Server-Upload', 'RFC-4180 CSV-Engine', 'Interne KI-Analyse'],
    story: {
      eyebrow: 'Prozess',
      title: 'Wie ClearAR Kapital zurückholt.',
      steps: [
        { num: '01', title: 'Importieren & Priorisieren', desc: 'CSV-Dateien importieren und Risiken automatisch nach Betrag × Verzugstagen ordnen.' },
        { num: '02', title: 'Souverän eskalieren', desc: 'Von freundlichen Erinnerungen bis zu druckfertigen HTML-Mahnschreiben mit Zinsberechnung.' },
        { num: '03', title: 'Realisieren & Auditieren', desc: 'Live-Bestand mit dem KI-Analysten abfragen und Vorstandsberichte lokal exportieren.' },
      ],
    },
    capabilities: { eyebrow: 'Präzisions-Architektur', title: 'Entwickelt für finanzielle Klarheit und entschlossenes Forderungsmanagement.' },
    roi: { eyebrow: 'ROI-Diagnose', title: 'Ehrlicher Erholungsrechner', subtitle: 'Vergleichen Sie den potenziellen Rückfluss mit der einmaligen Agency-Lizenz ($199).', balance: 'Offener Überfälliger Betrag', days: 'Ø Tage überfällig', lift: 'Erwartete Erholungsquote', apr: 'Jährlicher Verzugszins (%)', projected: 'Erwarteter Zahlungsrückfluss', fees: 'Aufgelaufene Mahngebühren', license: 'Agency Einmallizenz', net: 'Netto-Rückfluss', ratio: 'Deckungsquote', note: 'Annahme: Einfacher Zins nach 5 Tagen Kulanzfrist.' },
    compare: { eyebrow: 'Neutraler Vergleich', title: 'Architektur-Vergleich', dim: 'Dimension', trad: 'Klassische AR-SaaS', sheets: 'Tabellenkalkulation' },
    kpi: { outstanding: 'Gesamt Offen', overdue: 'Überfällig', fees: 'Mahngebühren', dso: 'Gewichtetes DSO', recovery: 'Schätzung Rückfluss', collected: 'Eingezogen' },
    buckets: { current: 'Aktuell', '1-30': '1–30 Tage', '31-60': '31–60 Tage', '61-90': '61–90 Tage', '90+': '90+ Tage' },
    workspace: { eyebrow: 'Forderungsbuch', addInvoice: 'Rechnung anlegen', importCsv: 'CSV importieren', template: 'Vorlage', exportCsv: 'CSV exportieren', agingTitle: 'Altersstruktur', agingHint: 'Klicken Sie auf ein Segment zum Filtern.', searchPlaceholder: 'Kunde, ID, Notiz suchen...', clearSample: 'Beispieldaten löschen', sampleBadge: 'Beispieldaten · Lokale Sandbox', sampleDesc: 'Vorgeladenes Demo-Portfolio.', escalate: 'Eskalieren', empty: 'Keine Rechnungen gefunden.' },
    analyst: {
      eyebrow: 'Interne Intelligenz',
      title: 'KI-Analyst & Berichte',
      subtitle: 'Prompt-basierte Datenanalyse und Berichterstellung direkt auf Ihrem Live-Bestand.',
      engineLocal: 'Lokal verifiziert',
      engineAi: 'KI-Erweitert (Gemini)',
      privacyLocal: '100% auf dem Gerät · Kein Datenversand',
      privacyAi: 'Sendet aggregierte Übersicht an Gemini (falls konfiguriert)',
      placeholder: 'Fragen Sie zu Ihrem Bestand (z.B. "Top-Risikokunden", "Vorstandsbericht")...',
      send: 'Analysieren',
      clearChat: 'Verlauf leeren',
      studioTitle: 'Berichts-Studio',
      savedTitle: 'Gespeicherte Berichte',
      exportHtml: 'HTML-Bericht',
      exportMd: 'Markdown',
      exportCsv: 'CSV',
      saveReport: 'Speichern',
      copyReport: 'Kopieren',
      emptyStudio: 'Führen Sie einen Prompt aus, um einen exportierbaren Bericht zu erstellen.',
      noSaved: 'Noch keine Berichte gespeichert.',
      prompts: [
        { cat: 'Analytics', label: 'AR-Gesundheit & Altersstruktur', q: 'executive AR health summary aging breakdown' },
        { cat: 'Risk', label: 'Top 5 Risikokunden', q: 'top 5 highest risk delinquent clients' },
        { cat: 'Forecast', label: '30/60/90-Tage Cash-Prognose', q: '30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: 'Vorstandsbericht erstellen', q: 'board-ready executive collections report' },
        { cat: 'Actions', label: 'Dringendste Eskalation', q: 'draft escalation summary for most urgent invoice' },
        { cat: 'Risk', label: 'Mahngebühren & Verzichtsszenario', q: 'total late fees waiver scenario' },
      ],
      drawerTitle: 'ClearAR Analyst',
      expand: 'Volles Studio öffnen',
    },
    pricing: { eyebrow: 'Lizenzen', title: 'Einmalzahlung. Kein Abo.', subtitle: 'Bezahlt sich bereits mit der ersten zurückgeholten Rechnung.', refundTitle: '14-Tage-Garantie', faqTitle: 'Häufige Fragen' },
    docs: { eyebrow: 'Dokumentation', title: 'Onboarding & Launch-Kit', formula: 'Verzugszins-Formel', csvSpec: 'RFC-4180 CSV-Spezifikation', launchKit: 'Launch-Assets' },
    settings: { eyebrow: 'Konfiguration', title: 'Einstellungen & Sicherheit', sender: 'Absenderprofil', lateFee: 'Mahngebühren-Regeln', payment: 'Zahlungslinks (nur HTTPS)', portability: 'Datenportabilität', analytics: 'Lokale Ereignis-Logs' },
  },
  hi: {
    brandSub: 'प्राइवेट AR डेस्क',
    nav: { landing: 'ओवरव्यू साइट', workspace: 'AR वर्कस्पेस', studio: 'एस्केलेशन स्टूडियो', analyst: 'AI एनालिस्ट व रिपोर्ट', pricing: 'कीमतें', docs: 'डॉक्स व लॉन्च', settings: 'सेटिंग्स व सुरक्षा' },
    hero: {
      badge: 'लोकल-फर्स्ट AR इंटेलिजेंस · पूर्ण गोपनीयता',
      titleStart: 'जो आपने कमाया है, उसे',
      titleAccent: 'वापस पाएं।',
      subtitle: 'पूरी तरह आपके ब्राउज़र में चलने वाला प्राइवेट-बैंकिंग स्तर का रिसीवेबल्स वर्कस्पेस। CSV इम्पोर्ट करें, विलंब शुल्क की गणना करें और इन-हाउस AI एनालिस्ट से लाइव रिपोर्ट बनाएं।',
      ctaPrimary: 'रिकवरी वर्कस्पेस खोलें',
      ctaSecondary: 'रिकवरी की गणना करें',
      openApp: 'वर्कस्पेस खोलें',
    },
    trust: ['100% ब्राउज़र स्टोरेज', 'जीरो सर्वर अपलोड', 'RFC-4180 CSV इंजन', 'इन-हाउस AI एनालिटिक्स'],
    story: {
      eyebrow: 'कार्य प्रणाली',
      title: 'ClearAR पूंजी कैसे वापस लाता है।',
      steps: [
        { num: '01', title: 'इम्पोर्ट और प्राथमिकता', desc: 'किसी भी अकाउंटिंग CSV को इम्पोर्ट करें और बकाया राशि × देरी के दिनों के अनुसार तुरंत रैंक करें।' },
        { num: '02', title: 'प्रभावी एस्केलेशन', desc: 'विनम्र रिमाइंडर से लेकर कानूनी ब्याज गणना सहित प्रिंटेबल HTML डिमांड लेटर तक।' },
        { num: '03', title: 'रिकवरी और ऑडिट', desc: 'इन-हाउस AI एनालिस्ट से लाइव प्रश्न पूछें और बोर्ड-रेडी रिपोर्ट तुरंत एक्सपोर्ट करें।' },
      ],
    },
    capabilities: { eyebrow: 'सटीक आर्किटेक्चर', title: 'वित्तीय नियंत्रण और निर्णायक वसूली के लिए निर्मित।' },
    roi: { eyebrow: 'ROI विश्लेषण', title: 'रिकवरी कैलकुलेटर', subtitle: '$199 के वन-टाइम Agency लाइसेंस के मुकाबले संभावित रिकवरी देखें।', balance: 'कुल बकाया राशि', days: 'औसत देरी (दिन)', lift: 'अपेक्षित रिकवरी सुधार', apr: 'वार्षिक विलंब ब्याज दर (%)', projected: 'अनुमानित रिकवरी नकद', fees: 'अर्जित विलंब शुल्क', license: 'Agency वन-टाइम लाइसेंस', net: 'शुद्ध लाभ क्षमता', ratio: 'रिकवरी कवरेज अनुपात', note: 'मान्यता: 5 दिन की छूट अवधि के बाद साधारण ब्याज।' },
    compare: { eyebrow: 'तटस्थ तुलना', title: 'आर्किटेक्चर तुलना', dim: 'मापदंड', trad: 'पारंपरिक AR SaaS', sheets: 'मैनुअल स्प्रेडशीट' },
    kpi: { outstanding: 'कुल बकाया', overdue: 'ओवरड्यू बैलेंस', fees: 'अर्जित विलंब शुल्क', dso: 'भारित DSO', recovery: 'अनुमानित रिकवरी', collected: 'कुल वसूली' },
    buckets: { current: 'वर्तमान', '1-30': '1–30 दिन', '31-60': '31–60 दिन', '61-90': '61–90 दिन', '90+': '90+ दिन' },
    workspace: { eyebrow: 'एग्जीक्यूटिव लेजर', addInvoice: 'इनवॉइस जोड़ें', importCsv: 'CSV इम्पोर्ट', template: 'टेम्पलेट', exportCsv: 'CSV एक्सपोर्ट', agingTitle: 'एजिंग जोखिम विश्लेषण', agingHint: 'फ़िल्टर करने के लिए किसी भी कार्ड पर क्लिक करें।', searchPlaceholder: 'क्लाइंट, ID, नोट्स खोजें...', clearSample: 'सैंपल डेटा हटाएं', sampleBadge: 'सैंपल डेटा · लोकल सैंडबॉक्स', sampleDesc: 'डेमो के लिए प्री-लोडेड पोर्टफोलियो।', escalate: 'एस्केलेट करें', empty: 'कोई इनवॉइस फ़िल्टर से मेल नहीं खाता।' },
    analyst: {
      eyebrow: 'इन-हाउस इंटेलिजेंस',
      title: 'ClearAR एनालिस्ट व रिपोर्ट्स',
      subtitle: 'प्रॉम्प्ट आधारित डेटा एनालिटिक्स और आपके लाइव लेजर से तुरंत रिपोर्ट निर्माण।',
      engineLocal: 'लोकल सत्यापित गणित',
      engineAi: 'AI संवर्धित (Gemini)',
      privacyLocal: '100% डिवाइस पर · कोई डेटा बाहर नहीं जाता',
      privacyAi: 'कॉन्फ़िगर होने पर सारांश Gemini को भेजता है',
      placeholder: 'अपने बकाया खातों के बारे में पूछें (जैसे "शीर्ष जोखिम वाले क्लाइंट", "बोर्ड रिपोर्ट")...',
      send: 'विश्लेषण करें',
      clearChat: 'चैट साफ़ करें',
      studioTitle: 'रिपोर्ट स्टूडियो कैनवास',
      savedTitle: 'सहेजी गई रिपोर्ट्स',
      exportHtml: 'HTML रिपोर्ट',
      exportMd: 'Markdown',
      exportCsv: 'CSV',
      saveReport: 'सहेजें',
      copyReport: 'कॉपी करें',
      emptyStudio: 'रिपोर्ट का पूर्वावलोकन और एक्सपोर्ट करने के लिए कोई भी प्रॉम्प्ट चलाएं।',
      noSaved: 'अभी तक कोई रिपोर्ट सहेजी नहीं गई है।',
      prompts: [
        { cat: 'Analytics', label: 'AR स्वास्थ्य और एजिंग विश्लेषण', q: 'executive AR health summary aging breakdown' },
        { cat: 'Risk', label: 'शीर्ष 5 उच्च जोखिम वाले क्लाइंट', q: 'top 5 highest risk delinquent clients' },
        { cat: 'Forecast', label: '30/60/90 दिन कैश रिकवरी पूर्वानुमान', q: '30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: 'बोर्ड-रेडी एग्जीक्यूटिव रिपोर्ट', q: 'board-ready executive collections report' },
        { cat: 'Actions', label: 'अति आवश्यक एस्केलेशन सारांश', q: 'draft escalation summary for most urgent invoice' },
        { cat: 'Risk', label: 'विलंब शुल्क व छूट परिदृश्य', q: 'total late fees waiver scenario' },
      ],
      drawerTitle: 'ClearAR एनालिस्ट',
      expand: 'पूरा स्टूडियो खोलें',
    },
    pricing: { eyebrow: 'लाइसेंसिंग', title: 'वन-टाइम लाइसेंस। कोई सब्सक्रिप्शन नहीं।', subtitle: 'पहले ही वसूल किए गए इनवॉइस पर लागत वसूल।', refundTitle: '14-दिन की रिफंड गारंटी', faqTitle: 'अक्सर पूछे जाने वाले प्रश्न' },
    docs: { eyebrow: 'डॉक्यूमेंटेशन', title: 'ऑनबोर्डिंग और लॉन्च किट', formula: 'विलंब शुल्क सूत्र', csvSpec: 'RFC-4180 CSV विनिर्देश', launchKit: 'फाउंडर लॉन्च किट' },
    settings: { eyebrow: 'कॉन्फ़िगरेशन', title: 'सेटिंग्स, सुरक्षा और डेटा', sender: 'प्रेषक प्रोफ़ाइल', lateFee: 'विलंब शुल्क नीति', payment: 'पेमेंट लिंक (केवल HTTPS)', portability: 'डेटा पोर्टेबिलिटी', analytics: 'लाइव लोकल एनालिटिक्स' },
  },
  ar: {
    brandSub: 'مكتب التحصيل الخاص',
    nav: { landing: 'الموقع العام', workspace: 'مساحة العمل', studio: 'استوديو التصعيد', analyst: 'المحلل الذكي والتقارير', pricing: 'الأسعار', docs: 'الأدلة والإطلاق', settings: 'الإعدادات والأمان' },
    hero: {
      badge: 'ذكاء تحصيل محلي · خصوصية بالتصميم',
      titleStart: 'استرد ما قمت',
      titleAccent: 'بكسبه.',
      subtitle: 'مساحة عمل لإدارة الذمم المدينة بمعايير البنوك الخاصة تعمل بالكامل داخل متصفحك. استورد ملفات CSV، واحسب غرامات التأخير القانونية، واستشر المحلل الذكي دون رفع أي بيانات للسحابة.',
      ctaPrimary: 'افتح مساحة الاسترداد',
      ctaSecondary: 'احسب الاسترداد',
      openApp: 'فتح التطبيق',
    },
    trust: ['حفظ محلي 100%', 'بدون رفع للخادم', 'محرك CSV قياسي', 'تحليلات ذكية داخلية'],
    story: {
      eyebrow: 'سير العمل',
      title: 'كيف يسترد ClearAR رأس المال.',
      steps: [
        { num: '01', title: 'الاستيراد والترتيب', desc: 'استورد أي ملف CSV ورتب الفواتير تلقائيًا حسب قيمة المبلغ × أيام التأخير.' },
        { num: '02', title: 'التصعيد بثقة', desc: 'انتقل بسلاسة من التذكير الودي إلى خطابات المطالبة الرسمية القابلة للطباعة.' },
        { num: '03', title: 'الاسترداد والتدقيق', desc: 'استعلم عن بياناتك عبر المحلل الذكي وصدّر تقارير جاهزة لمجلس الإدارة.' },
      ],
    },
    capabilities: { eyebrow: 'هندسة دقيقة', title: 'مصمم للانضباط المالي والتحصيل الحاسم.' },
    roi: { eyebrow: 'تحليل العائد', title: 'حاسبة الاسترداد الشفافة', subtitle: 'قارن السيولة المتوقع استردادها مع ترخيص الوكالة لمرة واحدة ($199).', balance: 'إجمالي الرصيد المتأخر', days: 'متوسط أيام التأخير', lift: 'نسبة التحسن المتوقعة', apr: 'معدل الفائدة السنوي (%)', projected: 'النقد المتوقع استرداده', fees: 'رسوم التأخير المستحقة', license: 'ترخيص الوكالة لمرة واحدة', net: 'صافي العائد المحتمل', ratio: 'نسبة التغطية', note: 'الافتراض: فائدة بسيطة بعد فترة سماح 5 أيام.' },
    compare: { eyebrow: 'مقارنة محايدة', title: 'المقارنة المعمارية', dim: 'المعيار', trad: 'أنظمة AR التقليدية', sheets: 'جداول البيانات اليدوية' },
    kpi: { outstanding: 'إجمالي المستحقات', overdue: 'المبلغ المتأخر', fees: 'رسوم التأخير', dso: 'متوسط أيام التحصيل', recovery: 'الاسترداد المقدر', collected: 'إجمالي المحصل' },
    buckets: { current: 'جاري', '1-30': '1–30 يوم', '31-60': '31–60 يوم', '61-90': '61–90 يوم', '90+': '90+ يوم' },
    workspace: { eyebrow: 'السجل التنفيذي', addInvoice: 'إضافة فاتورة', importCsv: 'استيراد CSV', template: 'نموذج', exportCsv: 'تصدير CSV', agingTitle: 'توزيع أعمار الديون', agingHint: 'انقر على أي فئة لتصفية السجل.', searchPlaceholder: 'ابحث عن عميل أو رقم فاتورة...', clearSample: 'مسح البيانات التجريبية', sampleBadge: 'بيانات تجريبية · بيئة محلية', sampleDesc: 'محفظة جاهزة للتجربة.', escalate: 'تصعيد', empty: 'لا توجد فواتير مطابقة.' },
    analyst: {
      eyebrow: 'ذكاء داخلي',
      title: 'المحلل الذكي والتقارير',
      subtitle: 'تحليلات فورية عبر الأوامر النصية وتوليد تقارير تنفيذية من بياناتك الحية.',
      engineLocal: 'حساب محلي موثوق',
      engineAi: 'ذكاء محسن (Gemini)',
      privacyLocal: '100% على جهازك · لا تغادر البيانات المتصفح',
      privacyAi: 'يرسل ملخصًا مجمعًا إلى Gemini عند التفعيل',
      placeholder: 'اسأل عن فواتيرك (مثل: "أعلى العملاء مخاطرة"، "تقرير مجلس الإدارة")...',
      send: 'تحليل',
      clearChat: 'مسح المحادثة',
      studioTitle: 'استوديو التقارير',
      savedTitle: 'التقارير المحفوظة',
      exportHtml: 'تقرير HTML',
      exportMd: 'Markdown',
      exportCsv: 'CSV',
      saveReport: 'حفظ',
      copyReport: 'نسخ',
      emptyStudio: 'نفذ أي أمر تحليلي لمعاينة وتصدير تقرير تنفيذي.',
      noSaved: 'لا توجد تقارير محفوظة بعد.',
      prompts: [
        { cat: 'Analytics', label: 'ملخص صحة التحصيل وأعمار الديون', q: 'executive AR health summary aging breakdown' },
        { cat: 'Risk', label: 'أعلى 5 عملاء مخاطرة', q: 'top 5 highest risk delinquent clients' },
        { cat: 'Forecast', label: 'توقعات التدفق النقدي 30/60/90 يوم', q: '30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: 'تقرير تنفيذي لمجلس الإدارة', q: 'board-ready executive collections report' },
        { cat: 'Actions', label: 'ملخص تصعيد لأهم فاتورة', q: 'draft escalation summary for most urgent invoice' },
        { cat: 'Risk', label: 'رسوم التأخير وسيناريو الإعفاء', q: 'total late fees waiver scenario' },
      ],
      drawerTitle: 'محلل ClearAR',
      expand: 'فتح الاستوديو الكامل',
    },
    pricing: { eyebrow: 'التراخيص', title: 'ترخيص لمرة واحدة. بدون اشتراكات.', subtitle: 'يغطي تكلفته من أول فاتورة يتم استردادها.', refundTitle: 'ضمان استرداد 14 يومًا', faqTitle: 'الأسئلة الشائعة' },
    docs: { eyebrow: 'الأدلة', title: 'دليل الإعداد وحقيبة الإطلاق', formula: 'معادلة رسوم التأخير', csvSpec: 'مواصفات CSV القياسية', launchKit: 'مواد الإطلاق' },
    settings: { eyebrow: 'الإعدادات', title: 'الإعدادات والأمان والبيانات', sender: 'بيانات المرسل', lateFee: 'سياسة رسوم التأخير', payment: 'روابط الدفع (HTTPS فقط)', portability: 'نقل البيانات', analytics: 'سجل التحليلات المحلي' },
  },
  ja: {
    brandSub: 'プライベートARデスク',
    nav: { landing: '概要サイト', workspace: 'ARワークスペース', studio: 'エスカレーション', analyst: 'AIアナリスト＆レポート', pricing: '料金プラン', docs: 'ドキュメント', settings: '設定・セキュリティ' },
    hero: {
      badge: 'ローカルファーストAR分析 · 設計からのプライバシー',
      titleStart: '正当に得た収益を、',
      titleAccent: '確実に回収。',
      subtitle: 'ブラウザ上で完結するプライベートバンク品質の売掛金管理ワークスペース。CSV取込、遅延損害金計算、5段階催促、内蔵AIアナリストをクラウド送信ゼロで利用できます。',
      ctaPrimary: 'ワークスペースを開く',
      ctaSecondary: '回収額を試算',
      openApp: '開く',
    },
    trust: ['100% ブラウザ保存', 'サーバー送信ゼロ', 'RFC-4180 CSV対応', '内蔵AIアナリスト'],
    story: {
      eyebrow: '運用フロー',
      title: 'ClearARの回収プロセス。',
      steps: [
        { num: '01', title: '取込と優先順位付け', desc: '会計ソフトのCSVを取り込み、金額×遅延日数で優先度を自動算出。' },
        { num: '02', title: '段階的エスカレーション', desc: '丁寧な確認メールから遅延損害金付きの正式な催告書HTMLまで即座に作成。' },
        { num: '03', title: '回収と監査ログ', desc: '内蔵AIアナリストへ質問し、経営会議向けレポートをワンクリックで出力。' },
      ],
    },
    capabilities: { eyebrow: '精密アーキテクチャ', title: '財務規律と迅速な回収のための設計。' },
    roi: { eyebrow: 'ROI診断', title: '回収試算シミュレーター', subtitle: '買い切りAgencyライセンス($199)に対する回収見込みを試算。', balance: '延滞総額', days: '平均遅延日数', lift: '期待回収率向上', apr: '年率遅延損害金 (%)', projected: '回収見込み額', fees: '発生遅延損害金', license: 'Agency買い切りライセンス', net: '純利益ポテンシャル', ratio: 'カバー率', note: '前提：猶予期間5日経過後の単利計算。運用上の試算です。' },
    compare: { eyebrow: '中立比較', title: 'アーキテクチャ比較', dim: '項目', trad: '従来型AR SaaS', sheets: '手作業スプレッドシート' },
    kpi: { outstanding: '未回収総額', overdue: '延滞残高', fees: '遅延損害金', dso: '加重DSO', recovery: '回収見込み', collected: '回収済み総額' },
    buckets: { current: '期日内', '1-30': '1–30日', '31-60': '31–60日', '61-90': '61–90日', '90+': '90日超' },
    workspace: { eyebrow: 'エグゼクティブ元帳', addInvoice: '請求書追加', importCsv: 'CSV取込', template: 'テンプレート', exportCsv: 'CSV出力', agingTitle: 'エイジング分析', agingHint: 'クリックして台帳をフィルタリング。', searchPlaceholder: '取引先・ID・備考を検索...', clearSample: 'サンプル削除', sampleBadge: 'サンプルデータ · ローカル', sampleDesc: 'デモ用の初期ポートフォリオです。', escalate: '催促', empty: '条件に一致する請求書がありません。' },
    analyst: {
      eyebrow: '内蔵インテリジェンス',
      title: 'ClearAR アナリスト＆レポート',
      subtitle: 'プロンプトで売掛金台帳を即座に分析し、経営向けレポートを生成。',
      engineLocal: 'ローカル検証計算',
      engineAi: 'AI拡張 (Gemini)',
      privacyLocal: '100% 端末内処理 · 外部送信なし',
      privacyAi: '設定時のみ集計スナップショットをGeminiへ送信',
      placeholder: '売掛金について質問（例：「上位リスク取引先」「経営レポート」）...',
      send: '分析',
      clearChat: '履歴消去',
      studioTitle: 'レポートスタジオ',
      savedTitle: '保存済みレポート',
      exportHtml: 'HTML出力',
      exportMd: 'Markdown',
      exportCsv: 'CSV出力',
      saveReport: '保存',
      copyReport: 'コピー',
      emptyStudio: 'プロンプトを実行すると、出力可能なレポートが表示されます。',
      noSaved: '保存済みレポートはありません。',
      prompts: [
        { cat: 'Analytics', label: 'AR健全性＆エイジング要約', q: 'executive AR health summary aging breakdown' },
        { cat: 'Risk', label: '高リスク延滞取引先 Top 5', q: 'top 5 highest risk delinquent clients' },
        { cat: 'Forecast', label: '30/60/90日 回収予測', q: '30/60/90 day cash recovery forecast' },
        { cat: 'Reports', label: '経営会議向け回収レポート', q: 'board-ready executive collections report' },
        { cat: 'Actions', label: '最優先案件の催促要約', q: 'draft escalation summary for most urgent invoice' },
        { cat: 'Risk', label: '遅延損害金＆減免試算', q: 'total late fees waiver scenario' },
      ],
      drawerTitle: 'ClearAR アナリスト',
      expand: 'スタジオを開く',
    },
    pricing: { eyebrow: 'ライセンス', title: '買い切りライセンス。月額不要。', subtitle: '最初の1件の回収で十分に元が取れる価格設定。', refundTitle: '14日間返金保証', faqTitle: 'よくある質問' },
    docs: { eyebrow: 'ドキュメント', title: '導入ガイド＆ローンチキット', formula: '遅延損害金計算式', csvSpec: 'RFC-4180 CSV仕様', launchKit: 'ローンチ素材' },
    settings: { eyebrow: '設定', title: '設定・セキュリティ・データ', sender: '差出人情報', lateFee: '遅延損害金ルール', payment: '決済リンク (HTTPSのみ)', portability: 'データ管理', analytics: 'ローカル分析ログ' },
  },
};

const DEFAULT_SAMPLE_INVOICES = [
  { id: 'INV-2026-101', clientName: 'Harborview Logistics', clientEmail: 'ap@harborviewlogistics.example', contactName: 'David Miller', issueDate: '2026-09-06', dueDate: '2026-10-06', amount: 4800, status: 'Escalated', stage: 3, notes: 'Q3 Freight Dashboard & Analytics Module', isSample: true, history: [{ stage: 1, timestamp: '2026-10-12T14:20:00.000Z', channel: 'Email' }, { stage: 2, timestamp: '2026-11-04T09:15:00.000Z', channel: 'Email' }, { stage: 3, timestamp: '2026-11-26T16:40:00.000Z', channel: 'Email' }] },
  { id: 'INV-2026-102', clientName: 'Northstar Dental Group', clientEmail: 'billing@northstardental.example', contactName: 'Sarah Jenkins', issueDate: '2026-10-04', dueDate: '2026-11-03', amount: 2250, status: 'Open', stage: 1, notes: 'Patient Booking Portal UX Redesign', isSample: true, history: [{ stage: 1, timestamp: '2026-11-10T11:00:00.000Z', channel: 'Email' }] },
  { id: 'INV-2026-103', clientName: 'Redbridge Architecture', clientEmail: 'accounts@redbridgearch.example', contactName: 'Elena Vance', issueDate: '2026-08-08', dueDate: '2026-09-08', amount: 6400, status: 'Escalated', stage: 4, notes: 'Commercial Portfolio Website Build & CMS', isSample: true, history: [{ stage: 1, timestamp: '2026-09-15T10:00:00.000Z', channel: 'Email' }, { stage: 2, timestamp: '2026-10-01T15:30:00.000Z', channel: 'Email' }] },
  { id: 'INV-2026-104', clientName: 'Maple & Co Retail', clientEmail: 'finance@maplecoretail.example', contactName: 'Marcus Chen', issueDate: '2026-11-01', dueDate: '2026-12-01', amount: 1650, status: 'Promised', stage: 1, notes: 'Holiday Campaign Email Automation Setup', isSample: true, history: [{ stage: 1, timestamp: '2026-12-06T16:10:00.000Z', channel: 'Email' }] },
  { id: 'INV-2026-105', clientName: 'Crestline Consulting', clientEmail: 'payables@crestlineconsult.example', contactName: 'Rachel Foster', issueDate: '2026-10-18', dueDate: '2026-11-17', amount: 3100, status: 'Partial', stage: 2, notes: 'Annual Financial Reporting Automation Scripts', isSample: true, history: [] },
  { id: 'INV-2026-106', clientName: 'CivicPulse Media', clientEmail: 'ap@civicpulsemedia.example', contactName: 'Jordan Brooks', issueDate: '2026-11-28', dueDate: '2026-12-28', amount: 1950, status: 'Open', stage: 0, notes: 'December Editorial Workflow Retainer', isSample: true, history: [] },
  { id: 'INV-2026-107', clientName: 'Oakmont HVAC', clientEmail: 'office@oakmonthvac.example', contactName: 'Tom Halstead', issueDate: '2026-11-07', dueDate: '2026-12-07', amount: 980, status: 'Open', stage: 0, notes: 'Local SEO Landing Pages & Schema Setup', isSample: true, history: [] },
  { id: 'INV-2026-108', clientName: 'Pinecrest Events', clientEmail: 'accounting@pinecrestevents.example', contactName: 'Claire Novak', issueDate: '2026-09-17', dueDate: '2026-10-17', amount: 5200, status: 'Disputed', stage: 2, notes: 'Ticketing Microsite & Sponsor Hub', isSample: true, history: [{ stage: 1, timestamp: '2026-10-25T13:00:00.000Z', channel: 'Email' }] },
  { id: 'INV-2026-109', clientName: 'Alderbrook Advisory', clientEmail: 'treasury@alderbrook.example', contactName: 'Nadia Sterling', issueDate: '2026-10-10', dueDate: '2026-11-09', amount: 4100, status: 'Paid', stage: 2, notes: 'Executive Board Deck & Data Pipeline', isSample: true, history: [{ stage: 1, timestamp: '2026-11-12T10:00:00.000Z', channel: 'Email' }] },
];

const DEFAULT_SENDER = {
  businessName: 'Northwind Digital Studio LLC',
  contactName: 'Morgan Vance',
  address: '410 Market Street, Suite 200, Austin, TX 78701',
  email: 'billing@yourstudio.example',
  phone: '+1 (512) 555-0194',
  taxId: 'EIN 88-4920144',
  paymentLink: 'https://pay.yourstudio.example/invoice',
  wireInstructions: 'ACH Routing: 021000021 · Account: ****4821 · Reference Invoice ID',
  defaultTerms: 'Net 30',
  annualInterestRate: 12,
  flatLateFee: 35,
  gracePeriodDays: 5,
  autoCalculateFees: true,
  jurisdictionNote: 'State of Texas / Standard Commercial Invoice Terms',
};

const DEFAULT_CHECKOUT_URLS = { solo: '', agency: '', firm: '' };

const PRICING_TIERS = [
  { id: 'starter', name: 'Starter', price: 0, period: 'forever', badge: 'Local Sandbox', desc: 'Inspect aging exposure, compute weighted DSO, and draft initial reminders in your browser.', features: ['RFC-4180 CSV import & validation', 'Interactive Aging Chart & KPI strip', 'Stages 1 & 2 templates', 'In-house Local AI Analyst', 'Zero external server uploads'], cta: 'Start Free', isPaid: false, recommended: false },
  { id: 'solo', name: 'Solo', price: 79, period: 'one-time', badge: 'Independent', desc: 'Complete 5-stage AR recovery studio for solo consultants, designers, and developers.', features: ['Unlimited invoices & audit trail logs', 'All 5 escalation stages + 3 tones', 'SMS/WhatsApp pings & 30s call scripts', 'Printable HTML/PDF demand letters', 'Formula-safe CSV ledger export'], cta: 'Acquire Solo — $79', isPaid: true, checkoutKey: 'solo', recommended: false },
  { id: 'agency', name: 'Agency', price: 199, period: 'one-time', badge: 'Recommended', desc: 'Multi-client workspace engine built for boutique agencies, fractional CFOs, and bookkeepers.', features: ['Everything in Solo License', 'Unlimited Client Workspaces', 'Distinct sender profiles & wire details', 'Saved Executive Reports Library', 'Commercial rights for client collections'], cta: 'Acquire Agency — $199', isPaid: true, checkoutKey: 'agency', recommended: true },
  { id: 'firm', name: 'Firm', price: 499, period: 'one-time', badge: 'Advisory', desc: 'Full licensing suite paired with structured portfolio playbooks for multi-partner practices.', features: ['Everything in Agency License', 'Partner-level escalation templates', 'Jurisdiction-ready letterhead presets', 'Full JSON workspace archive tooling', 'Direct founder onboarding checklist'], cta: 'Acquire Firm — $499', isPaid: true, checkoutKey: 'firm', recommended: false },
];

const ESCALATION_STAGES = [
  { num: 1, title: 'Friendly Check-in', desc: 'Polite year-end nudge' },
  { num: 2, title: 'Firm Reminder', desc: 'Past-due confirmation' },
  { num: 3, title: 'Late Fee Notice', desc: 'Accrued interest alert' },
  { num: 4, title: 'Executive Warning', desc: 'Account hold notice' },
  { num: 5, title: 'Final Formal Demand', desc: 'Written demand letter' },
];

const OBJECTIONS = [
  { id: 'not-received', title: '“We didn’t receive the invoice”', reply: 'Confirm the exact AP email on the line, resend Stage 2 immediately, and verify arrival before ending the call.' },
  { id: 'cash-flow', title: '“Cash flow delay right now”', reply: 'Offer a 50% immediate wire to clear goodwill, with a written calendar date for the remainder within 14 days.' },
  { id: 'scope-dispute', title: '“Scope dispute on one line item”', reply: 'Request remittance on the undisputed portion today and schedule a 15-minute review solely for the disputed item.' },
  { id: 'next-cycle', title: '“Approved for next payment cycle”', reply: 'Ask for the exact ACH/check run date and log the invoice status as “Promised”.' },
];

const FAQ_ITEMS = [
  { q: 'Does ClearAR connect to my bank account or upload invoice data?', a: 'No. ClearAR is strictly local-first. Every invoice, client contact, late-fee policy, and saved report resides exclusively in your browser localStorage.' },
  { q: 'How does the one-time license work compared to monthly AR SaaS?', a: 'Traditional AR automation platforms charge recurring monthly fees ($150–$500+/mo). ClearAR is licensed once with no subscription lock-in.' },
  { q: 'Does the ClearAR Analyst require an API key?', a: 'No. By default, ClearAR Analyst runs on the deterministic Local Engine (100% on-device, offline-ready, verified math). Optional Gemini AI synthesis is available via toggle.' },
  { q: 'Are generated demand letters legally binding?', a: 'Templates and late-fee calculations are provided strictly for operational and informational use. Consult qualified counsel for statutory limits in your jurisdiction.' },
];

// ============================================================================
// UTILITY FUNCTIONS (SECURITY, STORAGE, DATES, CSV, FORMULAS)
// ============================================================================
function safeGetStorage(key, fallback) {
  try {
    const raw = window.localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw);
  } catch {
    return fallback;
  }
}

function safeSetStorage(key, value) {
  try {
    window.localStorage.setItem(key, JSON.stringify(value));
    return true;
  } catch {
    return false;
  }
}

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}

function sanitizeCsvField(value) {
  if (value === null || value === undefined) return '""';
  let str = String(value);
  if (/^[=+\-@\t\r]/.test(str)) str = `'${str}`;
  return `"${str.replace(/"/g, '""')}"`;
}

function isSafeHttpsUrl(url) {
  if (!url || typeof url !== 'string') return false;
  try {
    return new URL(url.trim()).protocol === 'https:';
  } catch {
    return false;
  }
}

function parseDateSafe(dateStr) {
  if (!dateStr) return null;
  const d = new Date(`${dateStr}T00:00:00`);
  return isNaN(d.getTime()) ? null : d;
}

function daysBetween(dueDateStr, refDateStr) {
  const due = parseDateSafe(dueDateStr);
  const ref = parseDateSafe(refDateStr);
  if (!due || !ref) return 0;
  return Math.floor((ref.getTime() - due.getTime()) / (1000 * 60 * 60 * 24));
}

function getAgingBucket(daysOverdue) {
  if (daysOverdue <= 0) return 'current';
  if (daysOverdue <= 30) return '1-30';
  if (daysOverdue <= 60) return '31-60';
  if (daysOverdue <= 90) return '61-90';
  return '90+';
}

function calculateLateFee(amount, daysOverdue, sender) {
  if (sender.autoCalculateFees === false) return { interest: 0, flatFeeApplied: 0, totalFee: 0, totalDue: Number(amount) || 0, chargeableDays: 0 };
  const principal = Math.max(0, Number(amount) || 0);
  const annualRate = Math.max(0, Number(sender.annualInterestRate) || 0);
  const flatFee = Math.max(0, Number(sender.flatLateFee) || 0);
  const graceDays = Math.max(0, Number(sender.gracePeriodDays) || 0);
  if (daysOverdue <= graceDays) return { interest: 0, flatFeeApplied: 0, totalFee: 0, totalDue: principal, chargeableDays: 0 };
  const chargeableDays = daysOverdue - graceDays;
  const interest = principal * (annualRate / 100) * (chargeableDays / 365);
  return { interest, flatFeeApplied: flatFee, totalFee: interest + flatFee, totalDue: principal + interest + flatFee, chargeableDays };
}

function formatMoney(amount, currencyCode = 'USD', locale = 'en-US') {
  try {
    return new Intl.NumberFormat(locale, { style: 'currency', currency: currencyCode, minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(Number(amount) || 0);
  } catch {
    const cur = CURRENCIES[currencyCode] || CURRENCIES.USD;
    return `${cur.symbol}${(Number(amount) || 0).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  }
}

function formatMoneyCompact(amount, currencyCode = 'USD', locale = 'en-US') {
  try {
    return new Intl.NumberFormat(locale, { style: 'currency', currency: currencyCode, minimumFractionDigits: 0, maximumFractionDigits: 0 }).format(Number(amount) || 0);
  } catch {
    const cur = CURRENCIES[currencyCode] || CURRENCIES.USD;
    return `${cur.symbol}${Math.round(Number(amount) || 0).toLocaleString('en-US')}`;
  }
}

function getInitials(name) {
  if (!name) return 'AR';
  return name.split(/\s+/).slice(0, 2).map((p) => p[0] || '').join('').toUpperCase();
}

function parseCSV(text) {
  const rows = [];
  let row = [];
  let field = '';
  let inQuotes = false;
  for (let i = 0; i < text.length; i++) {
    const ch = text[i];
    const next = text[i + 1];
    if (inQuotes) {
      if (ch === '"' && next === '"') { field += '"'; i++; }
      else if (ch === '"') inQuotes = false;
      else field += ch;
    } else {
      if (ch === '"') inQuotes = true;
      else if (ch === ',') { row.push(field.trim()); field = ''; }
      else if (ch === '\r' && next === '\n') { row.push(field.trim()); if (row.some((c) => c !== '')) rows.push(row); row = []; field = ''; i++; }
      else if (ch === '\n' || ch === '\r') { row.push(field.trim()); if (row.some((c) => c !== '')) rows.push(row); row = []; field = ''; }
      else field += ch;
    }
  }
  if (field !== '' || row.length > 0) { row.push(field.trim()); if (row.some((c) => c !== '')) rows.push(row); }
  return rows;
}

function downloadBlob(content, filename, mimeType) {
  const blob = new Blob([content], { type: mimeType });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}

// ============================================================================
// LIQUID GLASS CURSOR CAUSTIC TRACKER
// ============================================================================
function handleGlassPointerMove(e) {
  const el = e.currentTarget;
  if (!el) return;
  const rect = el.getBoundingClientRect();
  el.style.setProperty('--mx', `${((e.clientX - rect.left) / rect.width) * 100}%`);
  el.style.setProperty('--my', `${((e.clientY - rect.top) / rect.height) * 100}%`);
}

// ============================================================================
// EDITORIAL IMAGE COMPONENT WITH ARCHITECTURAL SVG FALLBACK
// ============================================================================
function ArchitecturalImage({ src, alt, className = '', overlayClass = '' }) {
  const [failed, setFailed] = useState(false);
  return (
    <div className={`relative overflow-hidden ${className}`}>
      {!failed ? (
        <img
          src={src}
          alt={alt}
          loading="lazy"
          onError={() => setFailed(true)}
          className="w-full h-full object-cover transition-transform duration-700 group-hover:scale-105"
        />
      ) : (
        <svg viewBox="0 0 800 500" className="w-full h-full object-cover bg-[#060908]" preserveAspectRatio="xMidYMid slice" aria-label={alt}>
          <defs>
            <linearGradient id="archGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stopColor="#0D5C46" stopOpacity="0.65" />
              <stop offset="100%" stopColor="#060908" stopOpacity="1" />
            </linearGradient>
          </defs>
          <rect width="800" height="500" fill="url(#archGrad)" />
          <path d="M0 380 L220 200 L440 310 L680 120 L800 220 L800 500 L0 500 Z" fill="#101513" fillOpacity="0.7" />
          <path d="M120 500 L120 140 L340 80 L340 500" stroke="#C8A971" strokeOpacity="0.28" fill="none" strokeWidth="1.5" />
          <path d="M460 500 L460 190 L680 120 L680 500" stroke="#E7CEA0" strokeOpacity="0.2" fill="none" strokeWidth="1.5" />
        </svg>
      )}
      {overlayClass && <div className={`absolute inset-0 ${overlayClass}`} />}
    </div>
  );
}

// ============================================================================
// CONVEX LIQUID-GLASS MONOGRAM & ANIMATED ANALYST ORB
// ============================================================================
function ClearARLogo({ size = 34 }) {
  return (
    <div
      className="relative flex items-center justify-center rounded-[11px] shrink-0 overflow-hidden"
      style={{
        width: size,
        height: size,
        background: 'linear-gradient(145deg, rgba(16,185,129,0.28) 0%, rgba(6,9,8,0.92) 48%, rgba(200,169,113,0.32) 100%)',
        boxShadow: 'inset 0 1px 0 rgba(255,255,255,0.45), inset 0 -1px 0 rgba(200,169,113,0.35), 0 6px 18px rgba(6,9,8,0.32)',
        border: '1px solid rgba(231,206,160,0.45)',
      }}
    >
      <svg width={size * 0.72} height={size * 0.72} viewBox="0 0 36 36" fill="none" xmlns="http://www.w3.org/2000/svg" aria-label="ClearAR">
        <path d="M8.5 25L18 7.5L27.5 25H21.6L18 18.2L14.4 25H8.5Z" fill="#0D5C46" />
        <path d="M18 7.5L27.5 25H21.6L18 18.2V7.5Z" fill="#10B981" fillOpacity="0.88" />
        <circle cx="18" cy="27.2" r="2.6" fill="#E7CEA0" />
      </svg>
    </div>
  );
}

function AnalystOrb({ size = 28, thinking = false }) {
  return (
    <div className={`relative flex items-center justify-center rounded-full shrink-0 ${thinking ? 'animate-pulse' : ''}`} style={{ width: size, height: size }}>
      <svg width={size} height={size} viewBox="0 0 44 44" fill="none">
        <defs>
          <radialGradient id="lgOrbCore" cx="32%" cy="28%" r="72%">
            <stop offset="0%" stopColor="#FFF7E4" stopOpacity="0.95" />
            <stop offset="32%" stopColor="#E7CEA0" stopOpacity="0.85" />
            <stop offset="68%" stopColor="#10B981" stopOpacity="0.7" />
            <stop offset="100%" stopColor="#060908" />
          </radialGradient>
        </defs>
        <circle cx="22" cy="22" r="19" fill="url(#lgOrbCore)" />
        <circle cx="22" cy="22" r="19" stroke="rgba(255,255,255,0.55)" strokeWidth="1" />
        <ellipse cx="22" cy="22" rx="14" ry="7" transform="rotate(-24 22 22)" stroke="#E7CEA0" strokeOpacity="0.75" strokeWidth="1.2" className="origin-center animate-[spin_9s_linear_infinite]" />
        <path d="M16 22 L22 14 L28 22 L22 30 Z" fill="#FFFFFF" fillOpacity="0.92" />
      </svg>
    </div>
  );
}

// ============================================================================
// AMBIENT LIQUID GLASS BACKDROP + HIDDEN SVG REFRACTION FILTER
// ============================================================================
function LiquidAmbientBackdrop({ isDark, reducedMotion }) {
  return (
    <>
      {/* Hidden SVG refraction filter applied lightly ONLY to hero capsule badges so body text stays razor-sharp */}
      <svg width="0" height="0" className="absolute pointer-events-none" aria-hidden="true">
        <defs>
          <filter id="lg-refract-badge" x="-10%" y="-10%" width="120%" height="120%">
            <feTurbulence type="fractalNoise" baseFrequency="0.018 0.025" numOctaves="2" seed="7" result="noise" />
            <feDisplacementMap in="SourceGraphic" in2="noise" scale="2.2" xChannelSelector="R" yChannelSelector="G" />
          </filter>
        </defs>
      </svg>

      {/* GPU-composited drifting aurora/mesh liquid orbs */}
      <div className={`pointer-events-none fixed inset-0 overflow-hidden z-0 ${isDark ? 'bg-[#060908]' : 'bg-[#F3F0EA]'}`} aria-hidden="true">
        <div
          className={`absolute -top-32 -left-24 w-[560px] h-[560px] rounded-full blur-[110px] ${reducedMotion ? '' : 'lg-orb-a'}`}
          style={{ background: isDark ? 'radial-gradient(circle, rgba(16,185,129,0.24) 0%, rgba(13,92,70,0.08) 60%, transparent 100%)' : 'radial-gradient(circle, rgba(16,185,129,0.20) 0%, rgba(13,92,70,0.06) 65%, transparent 100%)' }}
        />
        <div
          className={`absolute top-1/4 -right-28 w-[520px] h-[520px] rounded-full blur-[120px] ${reducedMotion ? '' : 'lg-orb-b'}`}
          style={{ background: isDark ? 'radial-gradient(circle, rgba(200,169,113,0.22) 0%, rgba(231,206,160,0.06) 60%, transparent 100%)' : 'radial-gradient(circle, rgba(200,169,113,0.26) 0%, rgba(231,206,160,0.12) 65%, transparent 100%)' }}
        />
        <div
          className={`absolute -bottom-36 left-1/3 w-[600px] h-[600px] rounded-full blur-[120px] ${reducedMotion ? '' : 'lg-orb-c'}`}
          style={{ background: isDark ? 'radial-gradient(circle, rgba(31,91,107,0.22) 0%, rgba(6,9,8,0) 70%)' : 'radial-gradient(circle, rgba(255,255,255,0.85) 0%, rgba(31,91,107,0.10) 65%, transparent 100%)' }}
        />
        <div className="absolute inset-0 obsidian-grid opacity-70" />
      </div>
    </>
  );
}

// ============================================================================
// UPGRADE 3: ANIMATION HELPERS (REVEAL ON SCROLL + ANIMATED NUMBER)
// ============================================================================
function RevealOnScroll({ children, className = '', delay = 0 }) {
  const ref = useRef(null);
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    if (typeof IntersectionObserver === 'undefined') {
      setVisible(true);
      return;
    }
    const obs = new IntersectionObserver(
      ([entry]) => {
        if (entry.isIntersecting) {
          setVisible(true);
          obs.disconnect();
        }
      },
      { threshold: 0.08 }
    );
    obs.observe(el);
    return () => obs.disconnect();
  }, []);

  return (
    <div
      ref={ref}
      style={{ transitionDelay: `${delay}ms` }}
      className={`transition-all duration-700 ease-out ${visible ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-5'} ${className}`}
    >
      {children}
    </div>
  );
}

function AnimatedNumber({ value, formatter }) {
  const [display, setDisplay] = useState(value);
  const prevRef = useRef(value);

  useEffect(() => {
    const start = prevRef.current;
    const end = Number(value) || 0;
    if (start === end) return;
    const duration = 420;
    const startTime = performance.now();
    let rafId;
    const tick = (now) => {
      const progress = Math.min(1, (now - startTime) / duration);
      const eased = 1 - Math.pow(1 - progress, 3);
      setDisplay(start + (end - start) * eased);
      if (progress < 1) rafId = requestAnimationFrame(tick);
      else prevRef.current = end;
    };
    rafId = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(rafId);
  }, [value]);

  return <span>{formatter ? formatter(display) : Math.round(display).toLocaleString()}</span>;
}

// ============================================================================
// LANGUAGE SWITCHER DROPDOWN COMPONENT
// ============================================================================
function LanguageSwitcher({ lang, setLang, darkSurface = true }) {
  const [open, setOpen] = useState(false);
  const ref = useRef(null);
  const current = LANGUAGES.find((l) => l.code === lang) || LANGUAGES[0];

  useEffect(() => {
    const close = (e) => { if (ref.current && !ref.current.contains(e.target)) setOpen(false); };
    document.addEventListener('mousedown', close);
    return () => document.removeEventListener('mousedown', close);
  }, []);

  return (
    <div ref={ref} className="relative">
      <button
        onClick={() => setOpen((v) => !v)}
        className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-full border text-[11px] font-semibold transition ${
          darkSurface
            ? 'border-white/15 bg-white/[0.04] text-[#DFC28D] hover:bg-white/10'
            : 'border-[#0F1A17]/15 bg-white text-[#0F1A17] hover:border-[#C5A265]'
        }`}
        aria-label="Switch language"
      >
        <Globe className="w-3.5 h-3.5" />
        <span className="font-mono-num">{current.short}</span>
        <ChevronDown className={`w-3 h-3 transition-transform ${open ? 'rotate-180' : ''}`} />
      </button>
      {open && (
        <div className="absolute end-0 mt-2 w-44 rounded-2xl bg-[#090C0B] border border-[#C5A265]/30 shadow-2xl py-1.5 z-50 text-[#F6F4EF] animate-fade-in">
          {LANGUAGES.map((l) => {
            const active = l.code === lang;
            return (
              <button
                key={l.code}
                onClick={() => { setLang(l.code); setOpen(false); }}
                className={`w-full px-3.5 py-2 text-xs flex items-center justify-between transition ${
                  active ? 'bg-[#0E4D3B] text-white font-semibold' : 'text-[#9CA8A3] hover:bg-white/[0.06] hover:text-white'
                }`}
              >
                <span className="flex items-center gap-2">
                  <span className="font-mono-num text-[10px] opacity-75 w-5">{l.short}</span>
                  <span>{l.label}</span>
                </span>
                {active && <Check className="w-3.5 h-3.5 text-[#DFC28D]" />}
              </button>
            );
          })}
        </div>
      )}
    </div>
  );
}

// ============================================================================
// TEMPLATE & PRINTABLE HTML GENERATORS (LOCALIZED + XSS-SAFE)
// ============================================================================
function generateStageTemplate({ stage, invoice, daysOverdue, feeInfo, sender, tone, currency, locale, refDate }) {
  const principalStr = formatMoney(invoice.amount, currency, locale);
  const interestStr = formatMoney(feeInfo.interest, currency, locale);
  const flatFeeStr = formatMoney(feeInfo.flatFeeApplied, currency, locale);
  const totalFeeStr = formatMoney(feeInfo.totalFee, currency, locale);
  const totalDueStr = formatMoney(feeInfo.totalDue, currency, locale);
  const contact = invoice.contactName || invoice.clientName;
  const biz = sender.businessName || 'Our Company';
  const payLink = sender.paymentLink || '[Payment Link]';
  const greeting = tone === 'Diplomatic' ? `Hi ${contact},` : tone === 'Direct' ? `Hello ${contact},` : `Dear ${contact},`;
  const signoff = `${tone === 'Diplomatic' ? 'Warm regards,' : tone === 'Direct' ? 'Best regards,' : 'Sincerely,'}\n${sender.contactName ? `${sender.contactName}\n` : ''}${biz}\n${sender.email}`;

  switch (stage) {
    case 1:
      return {
        title: 'Stage 1: Friendly Check-in',
        subject: `Friendly check-in: Invoice ${invoice.id} (${principalStr})`,
        body: `${greeting}\n\nAs we finalize our year-end books, I wanted to share a brief check-in regarding Invoice ${invoice.id} for ${principalStr} (${invoice.notes || 'services rendered'}), due ${invoice.dueDate}.\n\nDirect payment link:\n${payLink}\n\nIf payment is already scheduled, please share the expected remittance date.\n\n${signoff}`,
      };
    case 2:
      return {
        title: 'Stage 2: Firm Reminder',
        subject: `Past Due Notice: Invoice ${invoice.id} (${principalStr}) — ${daysOverdue}d overdue`,
        body: `${greeting}\n\nI am following up regarding Invoice ${invoice.id} for ${principalStr}, now ${daysOverdue} days past due.\n\n${tone === 'Firm' ? 'Please confirm settlement today to prevent escalation.' : 'Please arrange remittance at your earliest convenience.'}\n\nPayment link:\n${payLink}\n\n${signoff}`,
      };
    case 3:
      return {
        title: 'Stage 3: Late Fee Notice',
        subject: `Notice of Accrued Late Fees: Invoice ${invoice.id} — Total Due ${totalDueStr}`,
        body: `${greeting}\n\nInvoice ${invoice.id} is now ${daysOverdue} days past due. Per our terms (${sender.defaultTerms}), late fees are accruing:\n\n• Principal: ${principalStr}\n• Interest (${sender.annualInterestRate}% APR × ${feeInfo.chargeableDays}d): ${interestStr}\n• Flat Admin Fee: ${flatFeeStr}\n• Total Fees: ${totalFeeStr}\n• UPDATED TOTAL DUE: ${totalDueStr}\n\nPlease remit within 5 business days:\n${payLink}\n\n${signoff}`,
      };
    case 4:
      return {
        title: 'Stage 4: Executive Warning',
        subject: `Executive Notice: Account Hold for Invoice ${invoice.id} (${totalDueStr})`,
        body: `${greeting}\n\nDespite prior outreach, Invoice ${invoice.id} remains unpaid at ${daysOverdue} days past due (${totalDueStr}).\n\nDeliverables for ${invoice.clientName} are placed on temporary administrative hold pending payment confirmation.\n\n${payLink}\n${sender.wireInstructions ? `Wire: ${sender.wireInstructions}` : ''}\n\n${signoff}`,
      };
    case 5:
    default:
      return {
        title: 'Stage 5: Final Formal Demand',
        subject: `FINAL WRITTEN DEMAND: Invoice ${invoice.id} — ${totalDueStr}`,
        body: `FINAL WRITTEN DEMAND FOR PAYMENT\nReference Date: ${refDate}\nTo: ${invoice.clientName} (Attn: ${contact})\nFrom: ${biz}, ${sender.address}\n\nFormal notice that Invoice ${invoice.id} remains unpaid (${daysOverdue} days past due).\n- Principal: ${principalStr}\n- Interest: ${interestStr}\n- Flat Fee: ${flatFeeStr}\n- TOTAL DEMANDED: ${totalDueStr}\n\nRemit within seven (7) calendar days via ${payLink}.\n\nOperational template only; not legal advice.\n\n${signoff}`,
      };
  }
}

function generatePrintableDemandHtml({ invoice, daysOverdue, feeInfo, sender, currency, locale, stageContent, refDate }) {
  return `<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"/><title>Demand Letter — ${escapeHtml(invoice.id)}</title>
<style>
body{font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;background:#F6F4EF;color:#090C0B;margin:0;padding:40px 20px}
.sheet{max-width:760px;margin:0 auto;background:#FFF;border:1px solid rgba(9,12,11,0.12);border-top:6px solid #0E4D3B;padding:48px}
.head{display:flex;justify-content:space-between;border-bottom:1px solid #E5E7E4;padding-bottom:20px;margin-bottom:28px}
.brand{font-size:22px;font-weight:800}.gold{width:44px;height:2px;background:#C5A265;margin:8px 0}
table{width:100%;border-collapse:collapse;margin:24px 0;font-family:ui-monospace,monospace;font-size:13px}
th{background:#F6F4EF;padding:10px 12px;text-align:left;border-bottom:1px solid #D5D8D5}
td{padding:10px 12px;border-bottom:1px solid #ECEEEB}.num{text-align:right}
.tot td{background:#090C0B;color:#DFC28D;font-weight:700;border:none}
.body{white-space:pre-wrap;line-height:1.7;font-size:13.5px;margin-top:20px}
.foot{margin-top:32px;padding-top:12px;border-top:1px solid #E5E7E4;font-size:11px;color:#6E7A75}
</style></head>
<body><div class="sheet">
<div class="head"><div><div class="brand">${escapeHtml(sender.businessName)}</div><div class="gold"></div><div style="font-size:12px;color:#52605B">${escapeHtml(sender.address)}<br/>${escapeHtml(sender.email)}</div></div>
<div style="text-align:right;font-size:12px;font-family:ui-monospace,monospace"><div><strong>${escapeHtml(invoice.id)}</strong></div><div>Ref: ${escapeHtml(refDate)}</div><div>Due: ${escapeHtml(invoice.dueDate)}</div><div style="color:#8A2230">Overdue: ${escapeHtml(daysOverdue)}d</div></div></div>
<p style="font-size:13px"><strong>To:</strong> ${escapeHtml(invoice.clientName)} · <strong>Attn:</strong> ${escapeHtml(invoice.contactName || invoice.clientName)}</p>
<table><thead><tr><th>Description</th><th class="num">Amount</th></tr></thead><tbody>
<tr><td>Principal — ${escapeHtml(invoice.notes || invoice.id)}</td><td class="num">${escapeHtml(formatMoney(invoice.amount, currency, locale))}</td></tr>
<tr><td>Simple Interest (${escapeHtml(sender.annualInterestRate)}% APR × ${escapeHtml(feeInfo.chargeableDays)}d)</td><td class="num">${escapeHtml(formatMoney(feeInfo.interest, currency, locale))}</td></tr>
<tr><td>Flat Administrative Fee</td><td class="num">${escapeHtml(formatMoney(feeInfo.flatFeeApplied, currency, locale))}</td></tr>
<tr class="tot"><td>Total Amount Demanded</td><td class="num">${escapeHtml(formatMoney(feeInfo.totalDue, currency, locale))}</td></tr>
</tbody></table>
<div class="body">${escapeHtml(stageContent.body)}</div>
<div class="foot">Generated locally by ClearAR. Operational template only; does not constitute legal advice.</div>
</div></body></html>`;
}

function generateExecutiveReportHtml(report, sender, currency, locale, refDate) {
  const rowsHtml = (report.rows || [])
    .map(
      (r) => `<tr><td>${escapeHtml(r.id)}</td><td>${escapeHtml(r.clientName)}</td><td class="num">${escapeHtml(r.daysOverdue)}d</td><td class="num">${escapeHtml(formatMoney(r.amount, currency, locale))}</td><td class="num">${escapeHtml(formatMoney(r.lateFee || 0, currency, locale))}</td></tr>`
    )
    .join('');
  const kpiHtml = (report.kpis || [])
    .map((k) => `<div class="kpi"><div class="kl">${escapeHtml(k.label)}</div><div class="kv">${escapeHtml(k.value)}</div></div>`)
    .join('');
  return `<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"/><title>${escapeHtml(report.title)}</title>
<style>
body{font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;background:#F6F4EF;color:#090C0B;padding:40px 20px;margin:0}
.sheet{max-width:860px;margin:0 auto;background:#FFF;border-top:6px solid #0E4D3B;padding:48px;border:1px solid rgba(9,12,11,0.1)}
h1{margin:0 0 6px;font-size:24px}.sub{color:#52605B;font-size:12px;margin-bottom:24px}
.kpis{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin:20px 0}
.kpi{background:#F6F4EF;padding:14px;border-radius:8px}.kl{font-size:10px;text-transform:uppercase;color:#6D7D77}.kv{font-family:ui-monospace,monospace;font-size:16px;font-weight:700;margin-top:4px;color:#0E4D3B}
table{width:100%;border-collapse:collapse;margin-top:20px;font-family:ui-monospace,monospace;font-size:12px}
th{background:#090C0B;color:#DFC28D;padding:10px;text-align:left}td{padding:9px 10px;border-bottom:1px solid #ECEEEB}.num{text-align:right}
p{line-height:1.65;font-size:13.5px;white-space:pre-wrap}
.foot{margin-top:28px;font-size:11px;color:#7A8782;border-top:1px solid #E5E7E4;padding-top:12px}
</style></head><body><div class="sheet">
<h1>${escapeHtml(report.title)}</h1>
<div class="sub">${escapeHtml(sender.businessName)} · Reference Date: ${escapeHtml(refDate)} · Engine: ${escapeHtml(report.engineLabel)}</div>
<div class="kpis">${kpiHtml}</div>
<p>${escapeHtml(report.summary)}</p>
${rowsHtml ? `<table><thead><tr><th>Invoice</th><th>Client</th><th class="num">Days Past</th><th class="num">Principal</th><th class="num">Late Fee</th></tr></thead><tbody>${rowsHtml}</tbody></table>` : ''}
<div class="foot">ClearAR Local Report Engine · Generated client-side with verified live ledger metrics.</div>
</div></body></html>`;
}

// ============================================================================
// UPGRADE 4: DETERMINISTIC IN-HOUSE ANALYTICS ENGINE (ZERO HALLUCINATION)
// ============================================================================
function runLocalAnalyticsQuery({ prompt, enrichedInvoices, kpis, workspace, locale }) {
  const q = prompt.toLowerCase();
  const cur = workspace.currency;
  const open = enrichedInvoices.filter((i) => i.status !== 'Paid' && i.status !== 'Written Off');
  const overdue = open.filter((i) => i.daysOverdue > 0).sort((a, b) => b.priorityScore - a.priorityScore);
  const top5 = overdue.slice(0, 5);

  const fmt = (n) => formatMoney(n, cur, locale);
  const fmtC = (n) => formatMoneyCompact(n, cur, locale);

  const baseKpis = [
    { label: 'Outstanding AR', value: fmtC(kpis.totalOutstanding) },
    { label: 'Overdue', value: fmtC(kpis.totalOverdue) },
    { label: 'Late Fees', value: fmt(kpis.totalLateFees) },
    { label: 'Weighted DSO', value: `${Math.round(kpis.weightedDSO)}d` },
  ];

  // Specific client or invoice lookup
  const matchedInv = enrichedInvoices.find(
    (inv) => q.includes(inv.id.toLowerCase()) || (inv.clientName.length > 3 && q.includes(inv.clientName.toLowerCase()))
  );
  if (matchedInv && !q.includes('top') && !q.includes('board') && !q.includes('forecast')) {
    return {
      title: `Account Diagnostic: ${matchedInv.clientName}`,
      summary: `Invoice ${matchedInv.id} (${matchedInv.clientName}) currently has a principal balance of ${fmt(matchedInv.amount)}, status "${matchedInv.status}", and is ${matchedInv.daysOverdue > 0 ? `${matchedInv.daysOverdue} days past due` : 'current'}. Accrued late fees stand at ${fmt(matchedInv.feeInfo.totalFee)} (total due ${fmt(matchedInv.feeInfo.totalDue)}). Follow-up logs recorded: ${(matchedInv.history || []).length}.`,
      chartType: 'donut',
      kpis: [
        { label: 'Principal', value: fmt(matchedInv.amount) },
        { label: 'Days Overdue', value: `${matchedInv.daysOverdue}d` },
        { label: 'Late Fee', value: fmt(matchedInv.feeInfo.totalFee) },
        { label: 'Total Due', value: fmt(matchedInv.feeInfo.totalDue) },
      ],
      rows: [{ id: matchedInv.id, clientName: matchedInv.clientName, daysOverdue: matchedInv.daysOverdue, amount: matchedInv.amount, lateFee: matchedInv.feeInfo.totalFee, status: matchedInv.status }],
      followUps: ['Draft an escalation summary for most urgent invoice', 'List top 5 highest risk delinquent clients', 'Create a board-ready executive collections report'],
    };
  }

  // Waiver / Late-fee scenario
  if (q.includes('waiv') || q.includes('fee') || q.includes('interest') || q.includes('मोर') || q.includes('recargo') || q.includes('pénalit') || q.includes('mahn')) {
    const pctMatch = q.match(/(\d{1,2})\s*%/);
    const waiverPct = pctMatch ? Math.min(100, Number(pctMatch[1])) : 50;
    const retainedFees = kpis.totalLateFees * (1 - waiverPct / 100);
    return {
      title: `Late-Fee Accrual & ${waiverPct}% Waiver Scenario`,
      summary: `Across ${overdue.length} overdue accounts, statutory late fees total ${fmt(kpis.totalLateFees)} (at ${workspace.sender.annualInterestRate}% APR + ${fmtC(workspace.sender.flatLateFee)} flat fee past ${workspace.sender.gracePeriodDays}d grace).\n\nUnder a ${waiverPct}% goodwill waiver in exchange for immediate settlement, you waive ${fmt(kpis.totalLateFees - retainedFees)} and still collect ${fmt(retainedFees)} in fees alongside ${fmt(kpis.totalOverdue)} in principal.`,
      chartType: 'bars',
      kpis: [
        { label: 'Total Accrued Fees', value: fmt(kpis.totalLateFees) },
        { label: `${waiverPct}% Waiver`, value: fmt(kpis.totalLateFees - retainedFees) },
        { label: 'Retained Fees', value: fmt(retainedFees) },
        { label: 'Total Recovery', value: fmtC(kpis.totalOverdue + retainedFees) },
      ],
      rows: top5.map((i) => ({ id: i.id, clientName: i.clientName, daysOverdue: i.daysOverdue, amount: i.amount, lateFee: i.feeInfo.totalFee, status: i.status })),
      followUps: ['Give me an executive AR health summary with aging breakdown', 'Generate a 30/60/90 day cash recovery forecast'],
    };
  }

  // 30 / 60 / 90 day forecast
  if (q.includes('forecast') || q.includes('30') || q.includes('90') || q.includes('pronóstico') || q.includes('prévision') || q.includes('prognose')) {
    const d30 = kpis.buckets.current.amount * 0.92 + kpis.buckets['1-30'].amount * 0.72 + kpis.buckets['31-60'].amount * 0.45;
    const d60 = d30 + kpis.buckets['31-60'].amount * 0.35 + kpis.buckets['61-90'].amount * 0.42;
    const d90 = d60 + kpis.buckets['61-90'].amount * 0.22 + kpis.buckets['90+'].amount * 0.4;
    return {
      title: '30 / 60 / 90-Day Cash Recovery Forecast',
      summary: `Based on transparent baseline aging weights applied to your live ${fmtC(kpis.totalOutstanding)} open ledger:\n• Next 30 days projected inflow: ${fmtC(d30)}\n• Cumulative 60 days projected inflow: ${fmtC(d60)}\n• Cumulative 90 days projected inflow: ${fmtC(d90)}\n\nNote: Assumes consistent Stage 2–4 follow-up cadence. Actual recovery timing depends on client liquidity.`,
      chartType: 'bars',
      kpis: [
        { label: '30-Day Inflow', value: fmtC(d30) },
        { label: '60-Day Cumul.', value: fmtC(d60) },
        { label: '90-Day Cumul.', value: fmtC(d90) },
        { label: 'Weighted Est.', value: fmtC(kpis.weightedRecovery) },
      ],
      rows: top5.map((i) => ({ id: i.id, clientName: i.clientName, daysOverdue: i.daysOverdue, amount: i.amount, lateFee: i.feeInfo.totalFee, status: i.status })),
      followUps: ['List top 5 highest risk delinquent clients', 'Create a board-ready executive collections report'],
    };
  }

  // Disputed filter
  if (q.includes('disput')) {
    const disputed = enrichedInvoices.filter((i) => i.status === 'Disputed');
    const sum = disputed.reduce((s, i) => s + i.amount, 0);
    return {
      title: 'Disputed Invoices Audit',
      summary: disputed.length > 0
        ? `There are ${disputed.length} disputed invoices totaling ${fmt(sum)}. Isolate undisputed line items for immediate partial settlement.`
        : 'There are currently zero disputed invoices in your active workspace.',
      chartType: 'donut',
      kpis: baseKpis,
      rows: disputed.map((i) => ({ id: i.id, clientName: i.clientName, daysOverdue: i.daysOverdue, amount: i.amount, lateFee: i.feeInfo.totalFee, status: i.status })),
      followUps: ['List top 5 highest risk delinquent clients', 'Give me an executive AR health summary'],
    };
  }

  // Urgent escalation draft
  if (q.includes('draft') || q.includes('urgent') || q.includes('escalat')) {
    const top = overdue[0];
    if (!top) return { title: 'No Overdue Accounts', summary: 'All invoices are currently settled or within terms.', chartType: 'donut', kpis: baseKpis, rows: [], followUps: ['Give me an executive AR health summary'] };
    return {
      title: `Urgent Escalation Brief: ${top.clientName}`,
      summary: `Highest-priority account is ${top.clientName} (${top.id}) with ${fmt(top.amount)} principal + ${fmt(top.feeInfo.totalFee)} late fees (${top.daysOverdue} days past due). Recommended next action: Issue Stage ${Math.min(5, Math.max(1, (top.stage || 0) + 1))} notice via Escalation Studio.\n\nClick the row below to jump straight into the Escalation & Demand Studio.`,
      chartType: 'bars',
      kpis: [
        { label: 'Priority Client', value: top.id },
        { label: 'Days Overdue', value: `${top.daysOverdue}d` },
        { label: 'Total Due', value: fmt(top.feeInfo.totalDue) },
        { label: 'Next Stage', value: `Stage ${Math.min(5, Math.max(1, (top.stage || 0) + 1))}` },
      ],
      rows: [top].map((i) => ({ id: i.id, clientName: i.clientName, daysOverdue: i.daysOverdue, amount: i.amount, lateFee: i.feeInfo.totalFee, status: i.status })),
      followUps: ['List top 5 highest risk delinquent clients', 'Create a board-ready executive collections report'],
    };
  }

  // Top 5 highest risk OR Board report OR Executive health summary
  const isBoard = q.includes('board') || q.includes('report') || q.includes('informe') || q.includes('rapport') || q.includes('bericht');
  return {
    title: isBoard ? `Board-Ready Executive Collections Report` : `Executive AR Health & Risk Summary`,
    summary: `Portfolio snapshot as of ${workspace.refDate} for ${workspace.name}:\n• Total Outstanding AR: ${fmt(kpis.totalOutstanding)} (${open.length} open invoices)\n• Overdue Exposure: ${fmt(kpis.totalOverdue)} (${kpis.overduePercent.toFixed(1)}% of total AR)\n• Weighted DSO: ${Math.round(kpis.weightedDSO)} days\n• Accrued Statutory Late Fees: ${fmt(kpis.totalLateFees)}\n• Aging-Weighted Recovery Estimate: ${fmt(kpis.weightedRecovery)}\n\nImmediate Priority: Concentrate outreach on the top ${top5.length} delinquent accounts listed below to unlock the largest cash inflow quickly.`,
    chartType: isBoard ? 'donut' : 'bars',
    kpis: baseKpis,
    rows: top5.map((i) => ({ id: i.id, clientName: i.clientName, daysOverdue: i.daysOverdue, amount: i.amount, lateFee: i.feeInfo.totalFee, status: i.status })),
    followUps: ['Generate a 30/60/90 day cash recovery forecast', 'Show total late fees and a 50% waiver scenario', 'Draft an escalation summary for most urgent invoice'],
  };
}

// ============================================================================
// INLINE MINI SVG CHARTS FOR CHAT & REPORT STUDIO
// ============================================================================
function MiniAgingBars({ kpis, currency, locale }) {
  const total = Math.max(1, kpis.totalOutstanding);
  return (
    <div className="space-y-1.5 my-2">
      {BUCKET_META.map((bm) => {
        const amt = kpis.buckets[bm.key]?.amount || 0;
        const pct = (amt / total) * 100;
        return (
          <div key={bm.key} className="flex items-center gap-2 text-[10px] font-mono-num">
            <span className="w-12 opacity-75">{bm.key}</span>
            <div className="flex-1 h-2 bg-black/10 dark:bg-white/10 rounded-full overflow-hidden">
              <div className="h-full rounded-full transition-all duration-700" style={{ width: `${Math.max(pct, amt > 0 ? 3 : 0)}%`, backgroundColor: bm.hex }} />
            </div>
            <span className="w-16 text-end font-semibold">{formatMoneyCompact(amt, currency, locale)}</span>
          </div>
        );
      })}
    </div>
  );
}

function MiniDonutChart({ kpis }) {
  const total = Math.max(1, kpis.totalOutstanding + kpis.totalCollected);
  const overduePct = (kpis.totalOverdue / total) * 100;
  const currentPct = (Math.max(0, kpis.totalOutstanding - kpis.totalOverdue) / total) * 100;
  const collectedPct = (kpis.totalCollected / total) * 100;
  const r = 28;
  const c = 2 * Math.PI * r;
  return (
    <div className="flex items-center gap-4 my-2">
      <svg width="72" height="72" viewBox="0 0 72 72" className="-rotate-90 shrink-0">
        <circle cx="36" cy="36" r={r} stroke="rgba(128,128,128,0.18)" strokeWidth="9" fill="none" />
        <circle cx="36" cy="36" r={r} stroke="#8A2230" strokeWidth="9" fill="none" strokeDasharray={`${(overduePct / 100) * c} ${c}`} />
        <circle cx="36" cy="36" r={r} stroke="#1F5B6B" strokeWidth="9" fill="none" strokeDasharray={`${(currentPct / 100) * c} ${c}`} strokeDashoffset={-((overduePct / 100) * c)} />
        <circle cx="36" cy="36" r={r} stroke="#0E4D3B" strokeWidth="9" fill="none" strokeDasharray={`${(collectedPct / 100) * c} ${c}`} strokeDashoffset={-(((overduePct + currentPct) / 100) * c)} />
      </svg>
      <div className="text-[11px] font-mono-num space-y-1">
        <div className="flex items-center gap-1.5"><span className="w-2 h-2 rounded-full bg-[#8A2230]" /> Overdue {overduePct.toFixed(0)}%</div>
        <div className="flex items-center gap-1.5"><span className="w-2 h-2 rounded-full bg-[#1F5B6B]" /> Current {currentPct.toFixed(0)}%</div>
        <div className="flex items-center gap-1.5"><span className="w-2 h-2 rounded-full bg-[#0E4D3B]" /> Collected {collectedPct.toFixed(0)}%</div>
      </div>
    </div>
  );
}

// ============================================================================
// ERROR BOUNDARY
// ============================================================================
class WorkspaceErrorBoundary extends React.Component {
  constructor(props) { super(props); this.state = { hasError: false, errorMessage: '' }; }
  static getDerivedStateFromError(error) { return { hasError: true, errorMessage: error?.message || 'Unexpected error.' }; }
  render() {
    if (this.state.hasError) {
      return (
        <div className="min-h-screen bg-[#090C0B] text-[#F6F4EF] flex items-center justify-center p-6">
          <div className="bg-[#101513] border border-white/10 rounded-2xl p-8 max-w-md w-full text-center">
            <AlertTriangle className="w-10 h-10 text-[#DFC28D] mx-auto mb-3" />
            <h2 className="text-lg font-semibold mb-2">Workspace Recovery Mode</h2>
            <p className="text-sm text-[#94A39D] mb-5">{this.state.errorMessage}</p>
            <button onClick={() => this.setState({ hasError: false, errorMessage: '' })} className="px-5 py-2.5 bg-[#0E4D3B] text-white rounded-xl text-sm font-medium">Restore Interface</button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}

// ============================================================================
// MAIN APPLICATION
// ============================================================================
export default function App() {
  useEffect(() => {
    const id = 'clearar-luxury-fonts-v3';
    if (!document.getElementById(id)) {
      const link = document.createElement('link');
      link.id = id;
      link.rel = 'stylesheet';
      link.href = 'https://fonts.googleapis.com/css2?family=Instrument+Serif:ital@0;1&family=JetBrains+Mono:wght@400;500;600;700&family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap';
      document.head.appendChild(link);
    }
  }, []);

  // Theme, Glass Intensity, Reduced Motion & Language (with RTL support)
  const [theme, setTheme] = useState(() => (safeGetStorage(THEME_KEY, 'light') === 'dark' ? 'dark' : 'light'));
  const isDark = theme === 'dark';
  useEffect(() => { safeSetStorage(THEME_KEY, theme); }, [theme]);

  const [glassIntensity, setGlassIntensity] = useState(() => {
    const saved = safeGetStorage(GLASS_KEY, 'balanced');
    return GLASS_PRESETS[saved] ? saved : 'balanced';
  });
  useEffect(() => { safeSetStorage(GLASS_KEY, glassIntensity); }, [glassIntensity]);

  const [reducedMotion, setReducedMotion] = useState(() => Boolean(safeGetStorage(MOTION_KEY, false)));
  useEffect(() => { safeSetStorage(MOTION_KEY, reducedMotion); }, [reducedMotion]);

  const [lang, setLang] = useState(() => {
    const saved = safeGetStorage(LANG_KEY, 'en');
    return TRANSLATIONS[saved] ? saved : 'en';
  });
  useEffect(() => { safeSetStorage(LANG_KEY, lang); }, [lang]);

  const langMeta = useMemo(() => LANGUAGES.find((l) => l.code === lang) || LANGUAGES[0], [lang]);
  const t = TRANSLATIONS[lang] || TRANSLATIONS.en;
  const glass = GLASS_PRESETS[glassIntensity] || GLASS_PRESETS.balanced;

  // Liquid Glass Theme Class Helpers
  const tCanvas = isDark ? 'text-[#F6F4EF]' : 'text-[#0C1411]';
  const tCard = 'lg-card';
  const tWell = isDark ? 'bg-white/[0.04] border border-white/[0.08]' : 'bg-[#0C1411]/[0.04] border border-[#0C1411]/[0.07]';
  const tMuted = isDark ? 'text-[#9CA8A3]' : 'text-[#4A5852]';
  const tSubtle = isDark ? 'text-[#73857E]' : 'text-[#6A7873]';
  const tInput = 'lg-input';

  // Navigation
  const [activeTab, setActiveTab] = useState('landing');
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  // Persisted Workspace State
  const [appState, setAppState] = useState(() => {
    const saved = safeGetStorage(STORAGE_KEY, null);
    if (saved && Array.isArray(saved.workspaces) && saved.workspaces.length > 0) return saved;
    return {
      workspaces: [{ id: 'ws-default', name: 'Northwind Studio', currency: 'USD', refDate: DEFAULT_REF_DATE, sender: { ...DEFAULT_SENDER }, invoices: DEFAULT_SAMPLE_INVOICES }],
      activeWorkspaceId: 'ws-default',
      checkoutUrls: { ...DEFAULT_CHECKOUT_URLS },
    };
  });
  useEffect(() => { safeSetStorage(STORAGE_KEY, appState); }, [appState]);

  const [analyticsEvents, setAnalyticsEvents] = useState(() => safeGetStorage(ANALYTICS_KEY, []));
  const [savedReports, setSavedReports] = useState(() => safeGetStorage(REPORTS_KEY, []));
  useEffect(() => { safeSetStorage(REPORTS_KEY, savedReports); }, [savedReports]);

  const activeWorkspace = useMemo(() => appState.workspaces.find((w) => w.id === appState.activeWorkspaceId) || appState.workspaces[0], [appState]);

  const trackEvent = useCallback((eventName, detail = '') => {
    const evt = { id: `${Date.now()}-${Math.random().toString(36).slice(2, 6)}`, event: eventName, workspace: activeWorkspace?.name || 'Default', detail: String(detail), timestamp: new Date().toISOString() };
    setAnalyticsEvents((prev) => { const next = [evt, ...prev].slice(0, 200); safeSetStorage(ANALYTICS_KEY, next); return next; });
  }, [activeWorkspace]);

  // UI Modals & Filters
  const [toast, setToast] = useState(null);
  const [invoiceModalOpen, setInvoiceModalOpen] = useState(false);
  const [editingInvoice, setEditingInvoice] = useState(null);
  const [csvModalOpen, setCsvModalOpen] = useState(false);
  const [checkoutModalTier, setCheckoutModalTier] = useState(null);
  const [newWorkspaceModalOpen, setNewWorkspaceModalOpen] = useState(false);
  const [newWorkspaceName, setNewWorkspaceName] = useState('');
  const [confirmActionModal, setConfirmActionModal] = useState(null);

  const [searchQuery, setSearchQuery] = useState('');
  const [bucketFilter, setBucketFilter] = useState('all');
  const [statusFilter, setStatusFilter] = useState('all');
  const [sortBy, setSortBy] = useState('priority');

  // Escalation Studio
  const [selectedInvoiceId, setSelectedInvoiceId] = useState(null);
  const [studioStage, setStudioStage] = useState(1);
  const [studioTone, setStudioTone] = useState('Direct');
  const [studioTab, setStudioTab] = useState('email');
  const [openObjection, setOpenObjection] = useState('not-received');

  // AI Analyst & Copilot Drawer
  const [copilotOpen, setCopilotOpen] = useState(false);
  const [analystEngine, setAnalystEngine] = useState('local'); // 'local' | 'gemini'
  const [analystInput, setAnalystInput] = useState('');
  const [analystThinking, setAnalystThinking] = useState(false);
  const [activeReport, setActiveReport] = useState(null);
  const [chatMessages, setChatMessages] = useState(() =>
    safeGetStorage(CHAT_KEY, [
      {
        id: 'welcome',
        role: 'assistant',
        engineLabel: 'Local Verified Math',
        title: 'ClearAR Analyst Ready',
        summary: 'Ask any question about your active workspace ledger — aging breakdown, top delinquent clients, 30/60/90-day cash recovery forecasts, late-fee waiver scenarios, or board-ready reports.',
        kpis: [],
        rows: [],
        followUps: ['Give me an executive AR health summary with aging breakdown', 'List top 5 highest risk delinquent clients', 'Create a board-ready executive collections report'],
        timestamp: new Date().toISOString(),
      },
    ])
  );
  useEffect(() => { safeSetStorage(CHAT_KEY, chatMessages.slice(-40)); }, [chatMessages]);

  // Pricing FAQ & ROI
  const [openFaq, setOpenFaq] = useState(0);
  const [roiBalance, setRoiBalance] = useState(28500);
  const [roiDays, setRoiDays] = useState(58);
  const [roiLift, setRoiLift] = useState(30);
  const [roiApr, setRoiApr] = useState(12);
  const roiRef = useRef(null);
  const compareRef = useRef(null);

  // Escape closes modals/drawers
  useEffect(() => {
    const onKey = (e) => {
      if (e.key === 'Escape') {
        setInvoiceModalOpen(false);
        setCsvModalOpen(false);
        setCheckoutModalTier(null);
        setNewWorkspaceModalOpen(false);
        setConfirmActionModal(null);
        setCopilotOpen(false);
        setMobileMenuOpen(false);
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  const showToast = useCallback((message) => {
    setToast({ message, id: Date.now() });
    setTimeout(() => setToast(null), 3200);
  }, []);

  const updateActiveWorkspace = useCallback((updater) => {
    setAppState((prev) => ({
      ...prev,
      workspaces: prev.workspaces.map((ws) => (ws.id === prev.activeWorkspaceId ? updater(ws) : ws)),
    }));
  }, []);

  // Computed Ledger & KPIs
  const enrichedInvoices = useMemo(() => {
    return activeWorkspace.invoices.map((inv) => {
      const closed = inv.status === 'Paid' || inv.status === 'Written Off';
      const daysOverdue = closed ? 0 : daysBetween(inv.dueDate, activeWorkspace.refDate);
      const bucket = getAgingBucket(daysOverdue);
      const feeInfo = closed ? { interest: 0, flatFeeApplied: 0, totalFee: 0, totalDue: inv.amount, chargeableDays: 0 } : calculateLateFee(inv.amount, daysOverdue, activeWorkspace.sender);
      const priorityScore = closed ? 0 : Math.max(0, daysOverdue) * inv.amount;
      return { ...inv, daysOverdue, bucket, feeInfo, priorityScore };
    });
  }, [activeWorkspace]);

  const kpis = useMemo(() => {
    let totalOutstanding = 0, totalOverdue = 0, totalLateFees = 0, weightedRecovery = 0, totalCollected = 0, weightedDaysNum = 0;
    const buckets = { current: { amount: 0, count: 0 }, '1-30': { amount: 0, count: 0 }, '31-60': { amount: 0, count: 0 }, '61-90': { amount: 0, count: 0 }, '90+': { amount: 0, count: 0 } };
    for (const inv of enrichedInvoices) {
      if (inv.status === 'Paid') { totalCollected += inv.amount; continue; }
      if (inv.status === 'Written Off') continue;
      totalOutstanding += inv.amount;
      buckets[inv.bucket].amount += inv.amount;
      buckets[inv.bucket].count += 1;
      weightedRecovery += inv.amount * (RECOVERY_WEIGHTS[inv.bucket] || 0.5);
      if (inv.daysOverdue > 0) {
        totalOverdue += inv.amount;
        totalLateFees += inv.feeInfo.totalFee;
        weightedDaysNum += inv.daysOverdue * inv.amount;
      }
    }
    return {
      totalOutstanding,
      totalOverdue,
      totalLateFees,
      weightedDSO: totalOutstanding > 0 ? weightedDaysNum / totalOutstanding : 0,
      weightedRecovery,
      totalCollected,
      overduePercent: totalOutstanding > 0 ? (totalOverdue / totalOutstanding) * 100 : 0,
      buckets,
      hasSampleData: activeWorkspace.invoices.some((i) => i.isSample),
    };
  }, [enrichedInvoices, activeWorkspace.invoices]);

  const filteredInvoices = useMemo(() => {
    return enrichedInvoices
      .filter((inv) => {
        if (bucketFilter !== 'all' && inv.bucket !== bucketFilter) return false;
        if (statusFilter !== 'all' && inv.status !== statusFilter) return false;
        if (searchQuery.trim()) {
          const q = searchQuery.toLowerCase();
          return inv.id.toLowerCase().includes(q) || inv.clientName.toLowerCase().includes(q) || (inv.notes || '').toLowerCase().includes(q);
        }
        return true;
      })
      .sort((a, b) => (sortBy === 'priority' ? b.priorityScore - a.priorityScore : sortBy === 'amount' ? b.amount - a.amount : sortBy === 'daysOverdue' ? b.daysOverdue - a.daysOverdue : (a.dueDate || '').localeCompare(b.dueDate || '')));
  }, [enrichedInvoices, bucketFilter, statusFilter, searchQuery, sortBy]);

  const selectedInvoice = useMemo(() => {
    if (selectedInvoiceId) {
      const f = enrichedInvoices.find((i) => i.id === selectedInvoiceId);
      if (f) return f;
    }
    return [...enrichedInvoices].filter((i) => i.status !== 'Paid' && i.status !== 'Written Off').sort((a, b) => b.priorityScore - a.priorityScore)[0] || enrichedInvoices[0] || null;
  }, [selectedInvoiceId, enrichedInvoices]);

  const studioContent = useMemo(() => {
    if (!selectedInvoice) return null;
    return generateStageTemplate({ stage: studioStage, invoice: selectedInvoice, daysOverdue: selectedInvoice.daysOverdue, feeInfo: selectedInvoice.feeInfo, sender: activeWorkspace.sender, tone: studioTone, currency: activeWorkspace.currency, locale: langMeta.locale, refDate: activeWorkspace.refDate });
  }, [selectedInvoice, studioStage, studioTone, activeWorkspace, langMeta.locale]);

  // Dual-Mode Analyst Execution
  const runAnalystPrompt = async (promptText) => {
    const clean = (promptText || '').trim();
    if (!clean || analystThinking) return;
    setAnalystInput('');
    const userMsg = { id: `u-${Date.now()}`, role: 'user', summary: clean, timestamp: new Date().toISOString() };
    setChatMessages((prev) => [...prev, userMsg]);
    setAnalystThinking(true);
    trackEvent('analyst_prompt', `${analystEngine}: ${clean.slice(0, 40)}`);

    const localResult = runLocalAnalyticsQuery({ prompt: clean, enrichedInvoices, kpis, workspace: activeWorkspace, locale: langMeta.locale });
    let finalResult = { ...localResult, engineLabel: t.analyst.engineLocal };

    if (analystEngine === 'gemini') {
      try {
        const apiKey = '';
        const apiUrl = `https://generativelanguage.googleapis.com/v1beta/models/gemini-3-flash-preview:generateContent?key=${apiKey}`;
        const snapshot = {
          workspace: activeWorkspace.name,
          currency: activeWorkspace.currency,
          refDate: activeWorkspace.refDate,
          totalOutstanding: Math.round(kpis.totalOutstanding),
          totalOverdue: Math.round(kpis.totalOverdue),
          totalLateFees: Math.round(kpis.totalLateFees),
          weightedDSO: Math.round(kpis.weightedDSO),
          topDelinquent: localResult.rows.slice(0, 5),
        };
        const res = await fetch(apiUrl, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({
            contents: [{ parts: [{ text: `You are ClearAR Analyst, a concise private-banking AR strategist. Reply in language "${langMeta.label}". Use ONLY this verified JSON snapshot:\n${JSON.stringify(snapshot)}\n\nUser question: ${clean}` }] }],
          }),
        });
        if (res.ok) {
          const data = await res.json();
          const text = data?.candidates?.[0]?.content?.parts?.[0]?.text;
          if (text) finalResult = { ...localResult, summary: text, engineLabel: t.analyst.engineAi };
        }
      } catch {
        finalResult = { ...localResult, engineLabel: `${t.analyst.engineLocal} (fallback)` };
      }
    }

    setTimeout(() => {
      const assistantMsg = { id: `a-${Date.now()}`, role: 'assistant', ...finalResult, timestamp: new Date().toISOString() };
      setChatMessages((prev) => [...prev, assistantMsg]);
      setActiveReport(assistantMsg);
      setAnalystThinking(false);
    }, analystEngine === 'local' ? 380 : 120);
  };

  // Actions
  const handleCopy = async (text, msg = 'Copied to clipboard') => {
    try { await navigator.clipboard.writeText(text); } catch {
      const ta = document.createElement('textarea');
      ta.value = text; document.body.appendChild(ta); ta.select(); document.execCommand('copy'); document.body.removeChild(ta);
    }
    showToast(msg);
  };

  // ROI Diagnostic Derived Values
  const roiChargeableDays = Math.max(0, roiDays - 5);
  const roiLateFees = roiBalance * (roiApr / 100) * (roiChargeableDays / 365);
  const roiRecovered = roiBalance * (roiLift / 100) + roiLateFees;
  const roiNetReturn = roiRecovered - 199;
  const roiPctBar = Math.min(100, Math.max(0, Math.round((roiRecovered / Math.max(1, roiBalance + roiLateFees)) * 100)));

  // Navigation Items & Onboarding Progress
  const overdueCount = useMemo(
    () => enrichedInvoices.filter((i) => i.status !== 'Paid' && i.status !== 'Written Off' && i.daysOverdue > 0).length,
    [enrichedInvoices]
  );

  const navItems = useMemo(
    () => [
      { id: 'workspace', label: t.nav.workspace, icon: LayoutDashboard, count: overdueCount },
      { id: 'studio', label: t.nav.studio, icon: Send, count: 0 },
      { id: 'analyst', label: t.nav.analyst, icon: Sparkles, count: savedReports.length },
      { id: 'pricing', label: t.nav.pricing, icon: CreditCard, count: 0 },
      { id: 'docs', label: t.nav.docs, icon: BookOpen, count: 0 },
      { id: 'settings', label: t.nav.settings, icon: Settings, count: 0 },
    ],
    [t, overdueCount, savedReports.length]
  );

  const onboardingSteps = useMemo(
    () => [
      { label: 'Import CSV or add a real invoice', done: activeWorkspace.invoices.some((i) => !i.isSample) },
      { label: 'Configure sender email & HTTPS link', done: activeWorkspace.sender.email !== DEFAULT_SENDER.email && isSafeHttpsUrl(activeWorkspace.sender.paymentLink) },
      { label: 'Log a follow-up in Escalation Studio', done: activeWorkspace.invoices.some((i) => (i.history || []).length > 0) },
      { label: 'Save an AI Analyst executive report', done: savedReports.length > 0 },
    ],
    [activeWorkspace, savedReports.length]
  );

  // Ledger & Follow-Up Handlers
  const handleStatusChange = (invoiceId, newStatus) => {
    updateActiveWorkspace((ws) => ({
      ...ws,
      invoices: ws.invoices.map((inv) => (inv.id === invoiceId ? { ...inv, status: newStatus } : inv)),
    }));
    trackEvent('status_updated', `${invoiceId} -> ${newStatus}`);
    showToast(`${invoiceId} marked as ${newStatus}`);
  };

  const handleDeleteInvoice = (invoiceId) => {
    setConfirmActionModal({
      title: `Delete ${invoiceId}?`,
      desc: 'This removes the invoice permanently from this browser workspace.',
      onConfirm: () => {
        updateActiveWorkspace((ws) => ({
          ...ws,
          invoices: ws.invoices.filter((inv) => inv.id !== invoiceId),
        }));
        if (selectedInvoiceId === invoiceId) setSelectedInvoiceId(null);
        trackEvent('invoice_deleted', invoiceId);
        showToast(`${invoiceId} removed`);
      },
    });
  };

  const handleLogFollowUp = (channel = 'Email') => {
    if (!selectedInvoice) return;
    const entry = { stage: studioStage, timestamp: new Date().toISOString(), channel };
    updateActiveWorkspace((ws) => ({
      ...ws,
      invoices: ws.invoices.map((inv) =>
        inv.id === selectedInvoice.id
          ? {
              ...inv,
              stage: Math.max(inv.stage || 0, studioStage),
              status: inv.status === 'Open' ? 'Escalated' : inv.status,
              history: [entry, ...(inv.history || [])],
            }
          : inv
      ),
    }));
    trackEvent('followup_logged', `${selectedInvoice.id} · Stage ${studioStage} (${channel})`);
    showToast(`Logged Stage ${studioStage} ${channel} follow-up`);
  };

  const handleDownloadCsvTemplate = () => {
    const sample = [
      ['InvoiceID', 'ClientName', 'ClientEmail', 'ContactName', 'DueDate', 'Amount', 'Notes'],
      ['INV-2026-201', 'Apex Advisory Group', 'ap@apexadvisory.example', 'Jordan Hayes', '2026-11-15', '3500', 'Q4 Retainer Services'],
    ]
      .map((row) => row.map(sanitizeCsvField).join(','))
      .join('\n');
    downloadBlob(sample, 'clearar-import-template.csv', 'text/csv;charset=utf-8;');
    showToast('CSV template downloaded');
  };

  const handleExportLedgerCsv = () => {
    const header = ['InvoiceID', 'ClientName', 'ClientEmail', 'DueDate', 'DaysOverdue', 'Bucket', 'Amount', 'LateFee', 'TotalDue', 'Status', 'Stage', 'Notes'];
    const rows = enrichedInvoices.map((inv) => [
      inv.id,
      inv.clientName,
      inv.clientEmail || '',
      inv.dueDate,
      inv.daysOverdue,
      inv.bucket,
      inv.amount.toFixed(2),
      inv.feeInfo.totalFee.toFixed(2),
      inv.feeInfo.totalDue.toFixed(2),
      inv.status,
      inv.stage || 0,
      inv.notes || '',
    ]);
    const csv = [header, ...rows].map((row) => row.map(sanitizeCsvField).join(',')).join('\n');
    downloadBlob(csv, `clearar-ledger-${activeWorkspace.refDate}.csv`, 'text/csv;charset=utf-8;');
    trackEvent('ledger_exported', `${enrichedInvoices.length} rows`);
    showToast('Ledger CSV exported');
  };

  // Report Studio Export & Save Handlers
  const handleSaveReport = (report) => {
    if (!report) return;
    const saved = { ...report, savedId: `rep-${Date.now()}`, savedAt: new Date().toISOString() };
    setSavedReports((prev) => [saved, ...prev].slice(0, 50));
    trackEvent('report_saved', report.title);
    showToast('Report saved to library');
  };

  const handleExportReportHtml = (report) => {
    if (!report) return;
    const html = generateExecutiveReportHtml(report, activeWorkspace.sender, activeWorkspace.currency, langMeta.locale, activeWorkspace.refDate);
    downloadBlob(html, `ClearAR-Report-${activeWorkspace.refDate}.html`, 'text/html;charset=utf-8;');
    trackEvent('report_exported_html', report.title);
    showToast('HTML report downloaded');
  };

  const handleExportReportMd = (report) => {
    if (!report) return;
    const kpiLines = (report.kpis || []).map((k) => `- **${k.label}:** ${k.value}`).join('\n');
    const rowLines = (report.rows || []).length > 0
      ? `\n\n| Invoice | Client | Days Overdue | Principal | Late Fee |\n| --- | --- | ---: | ---: | ---: |\n${report.rows.map((r) => `| ${r.id} | ${r.clientName} | ${r.daysOverdue}d | ${formatMoney(r.amount, activeWorkspace.currency, langMeta.locale)} | ${formatMoney(r.lateFee || 0, activeWorkspace.currency, langMeta.locale)} |`).join('\n')}`
      : '';
    const md = `# ${report.title}\n\n*Workspace:* ${activeWorkspace.name} · *Reference Date:* ${activeWorkspace.refDate} · *Engine:* ${report.engineLabel}\n\n${kpiLines ? `## Key Metrics\n${kpiLines}\n\n` : ''}${report.summary}${rowLines}\n`;
    downloadBlob(md, `ClearAR-Report-${activeWorkspace.refDate}.md`, 'text/markdown;charset=utf-8;');
    trackEvent('report_exported_md', report.title);
    showToast('Markdown report downloaded');
  };

  const handleExportReportCsv = (report) => {
    if (!report) return;
    const header = ['InvoiceID', 'ClientName', 'DaysOverdue', 'Principal', 'LateFee', 'Status'];
    const rows = (report.rows || []).map((r) => [r.id, r.clientName, r.daysOverdue, Number(r.amount || 0).toFixed(2), Number(r.lateFee || 0).toFixed(2), r.status || '']);
    const csv = [header, ...rows].map((row) => row.map(sanitizeCsvField).join(',')).join('\n');
    downloadBlob(csv, `ClearAR-Report-Extract-${activeWorkspace.refDate}.csv`, 'text/csv;charset=utf-8;');
    trackEvent('report_exported_csv', report.title);
    showToast('CSV extract downloaded');
  };

  // Shared Liquid Glass Design System CSS
  const globalStyles = (
    <style>{`
      :root {
        --lg-blur: ${reducedMotion ? '0px' : glass.blur};
        --lg-bright: ${isDark ? glass.brightDark : glass.brightLight};
        --lg-spec-top: ${isDark ? '0.26' : glass.specTop};
        --lg-bg-card: ${isDark ? `rgba(14, 20, 18, ${glass.alphaDark})` : `rgba(255, 255, 255, ${glass.alphaLight})`};
        --lg-bg-pane: ${isDark ? 'rgba(9, 13, 12, 0.72)' : 'rgba(248, 246, 241, 0.78)'};
        --lg-border: ${isDark ? 'rgba(255, 255, 255, 0.13)' : 'rgba(255, 255, 255, 0.85)'};
        --lg-border-outer: ${isDark ? 'rgba(200, 169, 113, 0.18)' : 'rgba(12, 20, 17, 0.08)'};
        --lg-shadow: ${isDark ? '0 16px 42px rgba(0,0,0,0.42), 0 1px 0 rgba(255,255,255,0.08) inset' : '0 14px 36px rgba(12,20,17,0.07), 0 1px 0 rgba(255,255,255,0.92) inset'};
        --lg-ink: ${isDark ? '#F6F4EF' : '#0C1411'};
      }
      .font-serif-accent { font-family: 'Instrument Serif', Georgia, serif; }
      .font-mono-num { font-family: 'JetBrains Mono', ui-monospace, monospace; font-variant-numeric: tabular-nums; }
      .obsidian-grid {
        background-image: radial-gradient(${isDark ? 'rgba(200,169,113,0.11)' : 'rgba(12,20,17,0.06)'} 1px, transparent 1px);
        background-size: 28px 28px;
      }
      .lg-pane, .lg-card, .lg-card-emerald, .lg-card-gold, .lg-nav, .lg-modal, .lg-sidebar {
        backdrop-filter: blur(var(--lg-blur)) saturate(185%) brightness(var(--lg-bright));
        -webkit-backdrop-filter: blur(var(--lg-blur)) saturate(185%) brightness(var(--lg-bright));
        color: var(--lg-ink);
      }
      .lg-card {
        position: relative;
        overflow: hidden;
        background: var(--lg-bg-card);
        border: 1px solid var(--lg-border-outer);
        box-shadow:
          var(--lg-shadow),
          inset 0 1px 0 0 rgba(255, 255, 255, var(--lg-spec-top)),
          inset 0 -1px 0 0 rgba(255, 255, 255, 0.06),
          inset 1px 0 0 0 rgba(255, 255, 255, 0.14);
        transition: transform 280ms cubic-bezier(0.22, 1, 0.36, 1), border-color 280ms ease, box-shadow 280ms ease;
      }
      .lg-card::before {
        content: '';
        pointer-events: none;
        position: absolute;
        inset: 0;
        opacity: 0;
        transition: opacity 280ms ease;
        background: radial-gradient(320px circle at var(--mx, 50%) var(--my, 50%), ${isDark ? 'rgba(231,206,160,0.14)' : 'rgba(255,255,255,0.65)'}, transparent 65%);
      }
      .lg-card:hover::before { opacity: 1; }
      .lg-card:active { transform: ${reducedMotion ? 'none' : 'scale(0.992)'}; }
      .lg-card-emerald {
        background: ${isDark ? 'linear-gradient(145deg, rgba(13,92,70,0.48), rgba(6,9,8,0.66))' : 'linear-gradient(145deg, rgba(13,92,70,0.12), rgba(255,255,255,0.72))'};
        border: 1px solid ${isDark ? 'rgba(16,185,129,0.34)' : 'rgba(13,92,70,0.22)'};
        box-shadow: var(--lg-shadow), inset 0 1px 0 rgba(255,255,255,0.35);
      }
      .lg-card-gold {
        background: ${isDark ? 'linear-gradient(145deg, rgba(200,169,113,0.20), rgba(6,9,8,0.72))' : 'linear-gradient(145deg, rgba(231,206,160,0.30), rgba(255,255,255,0.78))'};
        border: 1px solid rgba(200,169,113,0.45);
        box-shadow: var(--lg-shadow), inset 0 1px 0 rgba(255,255,255,0.48);
      }
      .lg-nav {
        background: ${isDark ? 'rgba(9, 13, 12, 0.72)' : 'rgba(255, 255, 255, 0.72)'};
        border: 1px solid ${isDark ? 'rgba(255,255,255,0.14)' : 'rgba(12,20,17,0.08)'};
        box-shadow: 0 14px 40px rgba(0,0,0,${isDark ? '0.42' : '0.09'}), inset 0 1px 0 rgba(255,255,255,${isDark ? '0.24' : '0.92'});
      }
      .lg-sidebar {
        background: ${isDark ? 'rgba(6, 9, 8, 0.78)' : 'rgba(6, 9, 8, 0.90)'};
        border-color: rgba(255,255,255,0.10);
        box-shadow: 8px 0 40px rgba(0,0,0,0.28), inset -1px 0 0 rgba(200,169,113,0.12);
      }
      .lg-input {
        background: ${isDark ? 'rgba(6, 9, 8, 0.68)' : 'rgba(255, 255, 255, 0.84)'};
        border: 1px solid ${isDark ? 'rgba(255,255,255,0.14)' : 'rgba(12,20,17,0.12)'};
        color: var(--lg-ink);
        transition: border-color 180ms ease, box-shadow 180ms ease;
      }
      .lg-input:focus {
        outline: none;
        border-color: #C8A971;
        box-shadow: 0 0 0 3px rgba(200,169,113,0.18);
      }
      .lg-modal {
        background: ${isDark ? 'rgba(12, 18, 16, 0.88)' : 'rgba(255, 255, 255, 0.90)'};
        border: 1px solid rgba(200,169,113,0.32);
        box-shadow: 0 28px 80px rgba(0,0,0,0.45), inset 0 1px 0 rgba(255,255,255,0.35);
      }
      .lg-pill-badge {
        background: rgba(255,255,255,0.08);
        border: 1px solid rgba(231,206,160,0.42);
        box-shadow: inset 0 1px 0 rgba(255,255,255,0.32);
        filter: ${reducedMotion ? 'none' : 'url(#lg-refract-badge)'};
      }
      @keyframes lgDriftA { 0%,100% { transform: translate3d(0,0,0) scale(1); } 50% { transform: translate3d(42px,28px,0) scale(1.08); } }
      @keyframes lgDriftB { 0%,100% { transform: translate3d(0,0,0) scale(1); } 50% { transform: translate3d(-36px,34px,0) scale(1.06); } }
      @keyframes lgDriftC { 0%,100% { transform: translate3d(0,0,0) scale(1); } 50% { transform: translate3d(28px,-30px,0) scale(1.05); } }
      .lg-orb-a { animation: lgDriftA 18s ease-in-out infinite; }
      .lg-orb-b { animation: lgDriftB 22s ease-in-out infinite; }
      .lg-orb-c { animation: lgDriftC 26s ease-in-out infinite; }
      @keyframes fadeInSlide { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
      .animate-fade-in { animation: ${reducedMotion ? 'none' : 'fadeInSlide 0.38s cubic-bezier(0.22, 1, 0.36, 1) forwards'}; }
      input[type=range].champagne-slider { -webkit-appearance: none; height: 4px; border-radius: 999px; outline: none; }
      input[type=range].champagne-slider::-webkit-slider-thumb { -webkit-appearance: none; width: 18px; height: 18px; border-radius: 50%; background: #E7CEA0; border: 2px solid #060908; cursor: pointer; box-shadow: 0 2px 10px rgba(0,0,0,0.35); }
      @media (prefers-reduced-motion: reduce) {
        .lg-orb-a, .lg-orb-b, .lg-orb-c, .animate-fade-in { animation: none !important; }
      }
    `}</style>
  );

  // ============================================================================
  // FLOATING GLOBAL AI COPILOT DRAWER
  // ============================================================================
  const floatingCopilot = (
    <>
      <button
        onClick={() => setCopilotOpen((v) => !v)}
        className="fixed bottom-5 end-5 z-40 group flex items-center gap-2.5 px-4 py-3 rounded-full bg-[#090C0B] text-[#F6F4EF] border border-[#C5A265]/50 shadow-[0_12px_36px_rgba(9,12,11,0.45)] hover:-translate-y-0.5 transition-all"
        aria-label="Open ClearAR Analyst"
      >
        <AnalystOrb size={24} thinking={analystThinking} />
        <span className="text-xs font-bold tracking-tight hidden sm:inline">{t.analyst.drawerTitle}</span>
      </button>

      {copilotOpen && (
        <div className="fixed inset-0 z-50 bg-black/40 backdrop-blur-[2px] flex justify-end" onClick={() => setCopilotOpen(false)}>
          <div
            className={`w-full max-w-md h-full flex flex-col shadow-2xl border-s animate-fade-in ${isDark ? 'bg-[#090C0B] border-white/10 text-[#F6F4EF]' : 'bg-[#F6F4EF] border-[#090C0B]/10 text-[#090C0B]'}`}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="p-4 border-b border-white/10 bg-[#090C0B] text-[#F6F4EF] flex items-center justify-between">
              <div className="flex items-center gap-2.5">
                <AnalystOrb size={28} thinking={analystThinking} />
                <div>
                  <div className="text-sm font-bold">{t.analyst.drawerTitle}</div>
                  <div className="text-[10px] text-[#DFC28D] font-mono-num">{analystEngine === 'local' ? t.analyst.engineLocal : t.analyst.engineAi}</div>
                </div>
              </div>
              <div className="flex items-center gap-1.5">
                <button
                  onClick={() => { setCopilotOpen(false); setActiveTab('analyst'); }}
                  className="p-1.5 rounded-lg border border-white/15 text-[#DFC28D] hover:bg-white/10"
                  title={t.analyst.expand}
                >
                  <Maximize2 className="w-4 h-4" />
                </button>
                <button onClick={() => setCopilotOpen(false)} className="p-1.5 rounded-lg hover:bg-white/10">
                  <X className="w-4 h-4" />
                </button>
              </div>
            </div>

            <div className="flex-1 overflow-y-auto p-4 space-y-3">
              {chatMessages.map((msg) => (
                <div key={msg.id} className={`rounded-2xl p-3.5 text-xs leading-relaxed ${msg.role === 'user' ? 'bg-[#0E4D3B] text-white ms-8' : `${tCard} me-4`}`}>
                  {msg.role === 'assistant' && msg.title && (
                    <div className="flex items-center justify-between gap-2 mb-1.5">
                      <span className="font-bold text-[#C5A265]">{msg.title}</span>
                      <span className="text-[9px] font-mono-num px-1.5 py-0.5 rounded bg-[#0E4D3B]/20 text-[#0E4D3B] dark:text-[#DFC28D]">{msg.engineLabel}</span>
                    </div>
                  )}
                  <div className="whitespace-pre-wrap">{msg.summary}</div>
                  {msg.chartType === 'bars' && <MiniAgingBars kpis={kpis} currency={activeWorkspace.currency} locale={langMeta.locale} />}
                  {msg.chartType === 'donut' && <MiniDonutChart kpis={kpis} />}
                  {msg.role === 'assistant' && (msg.rows || []).length > 0 && (
                    <button
                      onClick={() => { setActiveReport(msg); setCopilotOpen(false); setActiveTab('analyst'); }}
                      className="mt-2.5 text-[11px] font-bold text-[#C5A265] hover:underline flex items-center gap-1"
                    >
                      Open in Report Studio <ArrowUpRight className="w-3 h-3" />
                    </button>
                  )}
                </div>
              ))}
              {analystThinking && (
                <div className="flex items-center gap-2 text-xs text-[#C5A265] px-2">
                  <span className="w-2 h-2 rounded-full bg-[#C5A265] animate-bounce" />
                  <span className="w-2 h-2 rounded-full bg-[#177257] animate-bounce" style={{ animationDelay: '0.1s' }} />
                  <span className="w-2 h-2 rounded-full bg-[#DFC28D] animate-bounce" style={{ animationDelay: '0.2s' }} />
                </div>
              )}
            </div>

            <form
              onSubmit={(e) => { e.preventDefault(); runAnalystPrompt(analystInput); }}
              className={`p-3 border-t flex gap-2 ${isDark ? 'border-white/10 bg-[#101513]' : 'border-[#090C0B]/10 bg-white'}`}
            >
              <input
                type="text"
                value={analystInput}
                onChange={(e) => setAnalystInput(e.target.value)}
                placeholder={t.analyst.placeholder}
                className={`flex-1 px-3 py-2 rounded-xl text-xs focus:outline-none ${tInput}`}
              />
              <button type="submit" className="px-3.5 py-2 rounded-xl bg-[#0E4D3B] text-white text-xs font-bold hover:bg-[#177257]">
                <Send className="w-4 h-4" />
              </button>
            </form>
          </div>
        </div>
      )}
    </>
  );

  // ============================================================================
  // RENDER: MARKETING LANDING PAGE
  // ============================================================================
  if (activeTab === 'landing') {
    return (
      <WorkspaceErrorBoundary>
        <div
          dir={langMeta.dir}
          className={`relative min-h-screen transition-colors duration-300 ${tCanvas}`}
          style={{ fontFamily: "'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, sans-serif" }}
        >
          {globalStyles}
          <LiquidAmbientBackdrop isDark={isDark} reducedMotion={reducedMotion} />

          {/* Floating Liquid Glass Capsule Header */}
          <header className="fixed top-4 left-0 right-0 z-40 px-4 sm:px-6">
            <div className={`max-w-6xl mx-auto rounded-full px-4 sm:px-5 py-2.5 flex items-center justify-between lg-nav ${isDark ? 'text-[#F6F4EF]' : 'text-[#0C1411]'}`}>
              <button onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })} className="flex items-center gap-2.5">
                <ClearARLogo size={30} />
                <span className="font-bold tracking-tight text-sm sm:text-base">ClearAR</span>
              </button>
              <nav className={`hidden md:flex items-center gap-5 text-xs font-medium ${tMuted}`}>
                <button onClick={() => roiRef.current?.scrollIntoView({ behavior: 'smooth' })} className="hover:opacity-100 transition">{t.roi.title}</button>
                <button onClick={() => compareRef.current?.scrollIntoView({ behavior: 'smooth' })} className="hover:opacity-100 transition">{t.compare.title}</button>
                <button onClick={() => setActiveTab('analyst')} className="hover:text-[#C8A971] transition flex items-center gap-1"><Sparkles className="w-3 h-3 text-[#C8A971]" /> {t.nav.analyst}</button>
                <button onClick={() => setActiveTab('pricing')} className="hover:opacity-100 transition">{t.nav.pricing}</button>
              </nav>
              <div className="flex items-center gap-2">
                <LanguageSwitcher lang={lang} setLang={setLang} darkSurface={isDark} />
                <button
                  onClick={() => setTheme((prev) => (prev === 'dark' ? 'light' : 'dark'))}
                  className={`p-2 rounded-full border transition ${isDark ? 'border-white/15 text-[#E7CEA0] hover:bg-white/10' : 'border-[#0C1411]/12 text-[#0D5C46] hover:bg-black/5'}`}
                  aria-label="Toggle theme"
                >
                  {isDark ? <Sun className="w-3.5 h-3.5" /> : <Moon className="w-3.5 h-3.5" />}
                </button>
                <button
                  onClick={() => setActiveTab('workspace')}
                  className="px-4 py-2 rounded-full bg-[#E7CEA0] text-[#060908] text-xs font-bold hover:bg-[#C8A971] transition flex items-center gap-1 shadow-[0_6px_18px_rgba(200,169,113,0.3)]"
                >
                  {t.hero.openApp} <ArrowUpRight className="w-3.5 h-3.5" />
                </button>
              </div>
            </div>
          </header>

          {/* Editorial Liquid Glass Hero */}
          <section className="relative pt-32 pb-20 px-4 sm:px-6 overflow-hidden">
            <div className="relative z-10 max-w-5xl mx-auto text-center animate-fade-in">
              <div className={`inline-flex items-center gap-2 px-4 py-1.5 rounded-full text-[11px] font-semibold tracking-wider uppercase mb-7 lg-pill-badge ${isDark ? 'text-[#E7CEA0]' : 'text-[#0D5C46]'}`}>
                <Lock className="w-3 h-3" /> {t.hero.badge}
              </div>
              <h1 className="text-4xl sm:text-6xl lg:text-[68px] font-bold tracking-[-0.035em] leading-[1.08] max-w-4xl mx-auto">
                {t.hero.titleStart}{' '}
                <span className={`font-serif-accent italic font-normal tracking-normal text-[1.12em] ${isDark ? 'text-[#E7CEA0]' : 'text-[#0D5C46]'}`}>
                  {t.hero.titleAccent}
                </span>
              </h1>
              <p className={`mt-6 text-base sm:text-lg max-w-2xl mx-auto leading-relaxed ${tMuted}`}>{t.hero.subtitle}</p>
              <div className="mt-9 flex flex-wrap justify-center gap-3">
                <button
                  onClick={() => setActiveTab('workspace')}
                  className="px-7 py-3.5 rounded-full bg-[#0D5C46] text-white font-bold text-sm hover:bg-[#10B981] hover:-translate-y-0.5 transition-all shadow-[0_12px_28px_rgba(13,92,70,0.32)] flex items-center gap-2"
                >
                  {t.hero.ctaPrimary} <ChevronRight className="w-4 h-4" />
                </button>
                <button
                  onClick={() => roiRef.current?.scrollIntoView({ behavior: 'smooth' })}
                  className="px-7 py-3.5 rounded-full lg-card font-semibold text-sm hover:-translate-y-0.5 transition"
                >
                  {t.hero.ctaSecondary}
                </button>
              </div>
            </div>

            {/* Framed Live Liquid Glass Product Preview */}
            <RevealOnScroll className="relative z-10 max-w-5xl mx-auto mt-14">
              <div className="rounded-3xl lg-card overflow-hidden" onMouseMove={handleGlassPointerMove}>
                <div className={`px-5 py-3 border-b flex items-center justify-between text-[11px] ${isDark ? 'border-white/10 text-[#9CA8A3]' : 'border-[#0C1411]/8 text-[#4A5852]'}`}>
                  <div className="flex items-center gap-2">
                    <span className="w-2.5 h-2.5 rounded-full bg-[#8A2230]" />
                    <span className="w-2.5 h-2.5 rounded-full bg-[#C8A971]" />
                    <span className="w-2.5 h-2.5 rounded-full bg-[#10B981]" />
                    <span className="ms-2 font-mono-num font-semibold">ClearAR · Liquid Glass Live Preview</span>
                  </div>
                  <span className="font-mono-num text-[#C8A971]">{t.analyst.engineLocal}</span>
                </div>
                <div className="p-6 grid grid-cols-1 md:grid-cols-12 gap-4 items-center">
                  <div className="md:col-span-4 rounded-2xl overflow-hidden h-36 border border-white/20 group shadow-inner">
                    <ArchitecturalImage src={PHOTO_URLS.previewOffice} alt="Private Banking Office" className="w-full h-full" overlayClass="bg-gradient-to-t from-[#060908]/75 to-transparent" />
                  </div>
                  <div className="md:col-span-4 p-4 rounded-2xl lg-card-emerald">
                    <div className="text-[10px] uppercase tracking-wider opacity-80">{t.kpi.outstanding}</div>
                    <div className="text-2xl font-bold font-mono-num mt-1">
                      <AnimatedNumber value={kpis.totalOutstanding} formatter={(n) => formatMoneyCompact(n, activeWorkspace.currency, langMeta.locale)} />
                    </div>
                    <div className="text-[11px] mt-2 font-mono-num opacity-90">{t.kpi.dso}: {Math.round(kpis.weightedDSO)}d</div>
                  </div>
                  <div className="md:col-span-4 p-4 rounded-2xl lg-card-gold">
                    <div className="text-[10px] uppercase tracking-wider opacity-80">{t.kpi.fees}</div>
                    <div className="text-2xl font-bold font-mono-num mt-1">
                      <AnimatedNumber value={kpis.totalLateFees} formatter={(n) => formatMoney(n, activeWorkspace.currency, langMeta.locale)} />
                    </div>
                    <button onClick={() => setActiveTab('analyst')} className="text-[11px] mt-2 flex items-center gap-1 hover:underline font-semibold">
                      <Sparkles className="w-3 h-3" /> {t.nav.analyst}
                    </button>
                  </div>
                </div>
              </div>
            </RevealOnScroll>
          </section>

          {/* Trust Strip */}
          <div className={`border-y py-5 px-4 ${isDark ? 'border-white/[0.08] bg-[#0B100E]' : 'border-[#090C0B]/[0.08] bg-[#EFECE5]/70'}`}>
            <div className="max-w-5xl mx-auto grid grid-cols-2 md:grid-cols-4 gap-4 text-center text-xs font-semibold tracking-wide">
              {t.trust.map((item, i) => <div key={i} className={tMuted}>{item}</div>)}
            </div>
          </div>

          {/* UPGRADE 2: Visual Workflow Story Strip */}
          <section className="max-w-6xl mx-auto px-4 sm:px-6 py-20">
            <RevealOnScroll>
              <div className="max-w-2xl mb-10">
                <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#C5A265] mb-2">{t.story.eyebrow}</div>
                <h2 className="text-3xl sm:text-4xl font-bold tracking-tight">{t.story.title}</h2>
              </div>
            </RevealOnScroll>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {t.story.steps.map((step, i) => {
                const imgs = [PHOTO_URLS.step1, PHOTO_URLS.step2, PHOTO_URLS.step3];
                const Icons = [FileSpreadsheet, Send, BarChart3];
                const Icon = Icons[i];
                return (
                  <RevealOnScroll key={i} delay={i * 90}>
                    <div className={`group rounded-2xl overflow-hidden border h-full flex flex-col transition-all hover:-translate-y-1 hover:border-[#C5A265]/60 ${tCard}`}>
                      <div className="relative h-48">
                        <ArchitecturalImage src={imgs[i]} alt={step.title} className="w-full h-full" overlayClass="bg-gradient-to-t from-[#090C0B]/90 via-[#0E4D3B]/35 to-transparent" />
                        <div className="absolute bottom-4 start-4 end-4 flex items-center justify-between text-[#F6F4EF]">
                          <span className="font-serif-accent text-3xl text-[#DFC28D]">{step.num}</span>
                          <div className="w-9 h-9 rounded-full bg-[#090C0B]/70 border border-[#C5A265]/40 flex items-center justify-center"><Icon className="w-4 h-4 text-[#DFC28D]" /></div>
                        </div>
                      </div>
                      <div className="p-6 flex-1">
                        <h3 className="text-lg font-bold tracking-tight mb-2">{step.title}</h3>
                        <p className={`text-sm leading-relaxed ${tMuted}`}>{step.desc}</p>
                      </div>
                    </div>
                  </RevealOnScroll>
                );
              })}
            </div>
          </section>

          {/* ROI Calculator */}
          <section ref={roiRef} className="max-w-6xl mx-auto px-4 sm:px-6 pb-20">
            <RevealOnScroll>
              <div className="rounded-3xl overflow-hidden border border-[#090C0B]/[0.1] grid grid-cols-1 lg:grid-cols-12 shadow-xl">
                <div className={`lg:col-span-7 p-8 sm:p-10 ${isDark ? 'bg-[#101513]' : 'bg-white'}`}>
                  <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#C5A265] mb-2">{t.roi.eyebrow}</div>
                  <h2 className="text-2xl sm:text-3xl font-bold tracking-tight mb-2">{t.roi.title}</h2>
                  <p className={`text-sm mb-8 ${tMuted}`}>{t.roi.subtitle}</p>
                  <div className="space-y-6">
                    {[
                      { label: t.roi.balance, val: roiBalance, set: setRoiBalance, min: 2000, max: 200000, step: 1000, disp: `$${roiBalance.toLocaleString()}` },
                      { label: t.roi.days, val: roiDays, set: setRoiDays, min: 10, max: 180, step: 1, disp: `${roiDays}d` },
                      { label: t.roi.lift, val: roiLift, set: setRoiLift, min: 5, max: 65, step: 1, disp: `${roiLift}%` },
                      { label: t.roi.apr, val: roiApr, set: setRoiApr, min: 0, max: 24, step: 1, disp: `${roiApr}%` },
                    ].map((s, idx) => (
                      <div key={idx}>
                        <div className="flex justify-between text-xs font-semibold mb-2">
                          <span>{s.label}</span>
                          <span className="font-mono-num text-[#0E4D3B] dark:text-[#DFC28D]">{s.disp}</span>
                        </div>
                        <input type="range" min={s.min} max={s.max} step={s.step} value={s.val} onChange={(e) => s.set(Number(e.target.value))} className="w-full champagne-slider" style={{ background: isDark ? '#1F2E29' : '#E2DED4' }} />
                      </div>
                    ))}
                  </div>
                </div>
                <div className="lg:col-span-5 bg-[#090C0B] text-[#F6F4EF] p-8 sm:p-10 flex flex-col justify-between obsidian-grid">
                  <div>
                    <div className="text-[11px] uppercase tracking-[0.14em] text-[#9CA8A3] mb-2">{t.roi.projected}</div>
                    <div className="text-4xl sm:text-5xl font-bold font-mono-num text-[#DFC28D]">
                      <AnimatedNumber value={roiRecovered} formatter={(n) => `$${Math.round(n).toLocaleString()}`} />
                    </div>
                    <div className="mt-6 space-y-3 text-xs font-mono-num border-t border-white/10 pt-5">
                      <div className="flex justify-between"><span className="text-[#9CA8A3]">{t.roi.fees}</span><span>${Math.round(roiLateFees).toLocaleString()}</span></div>
                      <div className="flex justify-between"><span className="text-[#9CA8A3]">{t.roi.license}</span><span className="text-[#EA8C99]">−$199</span></div>
                      <div className="flex justify-between text-sm font-bold pt-2 border-t border-white/10"><span>{t.roi.net}</span><span className="text-[#177257]">${Math.round(roiNetReturn).toLocaleString()}</span></div>
                    </div>
                    <div className="mt-6">
                      <div className="flex justify-between text-[11px] text-[#9CA8A3] mb-1.5 font-mono-num"><span>{t.roi.ratio}</span><span>{roiPctBar}%</span></div>
                      <div className="h-2 bg-white/10 rounded-full overflow-hidden"><div className="h-full bg-[#DFC28D] rounded-full transition-all duration-300" style={{ width: `${roiPctBar}%` }} /></div>
                    </div>
                  </div>
                  <p className="text-[11px] text-[#6D7D77] mt-8 leading-relaxed">{t.roi.note}</p>
                </div>
              </div>
            </RevealOnScroll>
          </section>

          {/* Competitor Comparison Table */}
          <section ref={compareRef} className="max-w-6xl mx-auto px-4 sm:px-6 pb-24">
            <RevealOnScroll>
              <div className={`rounded-2xl p-6 sm:p-10 ${tCard}`}>
                <div className="mb-6">
                  <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#C5A265] mb-2">{t.compare.eyebrow}</div>
                  <h2 className="text-2xl font-bold tracking-tight">{t.compare.title}</h2>
                </div>
                <div className="overflow-x-auto">
                  <table className="w-full text-sm min-w-[620px] border-collapse">
                    <thead>
                      <tr className={`border-b text-[11px] uppercase tracking-wider ${isDark ? 'border-white/10 text-[#9CA8A3]' : 'border-[#090C0B]/10 text-[#7A8782]'}`}>
                        <th className="py-3 pe-4 text-start">{t.compare.dim}</th>
                        <th className={`py-3 px-4 text-start font-bold rounded-t-lg ${isDark ? 'bg-[#0E4D3B]/30 text-[#DFC28D]' : 'bg-[#E9F4F0] text-[#0E4D3B]'}`}>ClearAR</th>
                        <th className="py-3 px-4 text-start">{t.compare.trad}</th>
                        <th className="py-3 ps-4 text-start">{t.compare.sheets}</th>
                      </tr>
                    </thead>
                    <tbody className={`divide-y ${isDark ? 'divide-white/[0.06]' : 'divide-[#090C0B]/[0.06]'}`}>
                      {[
                        ['Pricing', '$0 Free / $79–$499 one-time', '~$150–$500+/mo', 'Free (manual effort)'],
                        ['Privacy', '100% browser localStorage', 'Cloud third-party', 'Local / shared drive'],
                        ['AI Analytics', 'Built-in local engine + optional Gemini', 'Higher-tier add-on', 'Manual pivot tables'],
                        ['Escalations', '5-stage + printable HTML demand', 'Email rules only', 'Manual Word docs'],
                      ].map(([d, c1, c2, c3], idx) => (
                        <tr key={idx}>
                          <td className="py-3.5 pe-4 font-semibold">{d}</td>
                          <td className={`py-3.5 px-4 font-semibold ${isDark ? 'bg-[#0E4D3B]/15 text-[#DFC28D]' : 'bg-[#E9F4F0]/50 text-[#0E4D3B]'}`}>{c1}</td>
                          <td className={`py-3.5 px-4 ${tMuted}`}>{c2}</td>
                          <td className={`py-3.5 ps-4 ${tMuted}`}>{c3}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </RevealOnScroll>
          </section>

          {floatingCopilot}
        </div>
      </WorkspaceErrorBoundary>
    );
  }

  // ============================================================================
  // RENDER: EXECUTIVE LIQUID GLASS APPLICATION SHELL
  // ============================================================================
  return (
    <WorkspaceErrorBoundary>
      <div
        dir={langMeta.dir}
        className={`relative min-h-screen flex flex-col lg:flex-row transition-colors duration-300 ${tCanvas}`}
        style={{ fontFamily: "'Plus Jakarta Sans', -apple-system, BlinkMacSystemFont, sans-serif" }}
      >
        {globalStyles}
        <LiquidAmbientBackdrop isDark={isDark} reducedMotion={reducedMotion} />

        {/* Mobile Top Header */}
        <header className="lg:hidden relative z-30 lg-sidebar text-[#F6F4EF] px-4 py-3 flex items-center justify-between border-b border-white/10 sticky top-0">
          <button onClick={() => setActiveTab('landing')} className="flex items-center gap-2"><ClearARLogo size={28} /><span className="font-bold">ClearAR</span></button>
          <div className="flex items-center gap-2">
            <LanguageSwitcher lang={lang} setLang={setLang} darkSurface={true} />
            <button onClick={() => setTheme((prev) => (prev === 'dark' ? 'light' : 'dark'))} className="p-2 rounded-lg border border-white/10 text-[#E7CEA0]">{isDark ? <Sun className="w-4 h-4" /> : <Moon className="w-4 h-4" />}</button>
            <button onClick={() => setMobileMenuOpen((v) => !v)} className="p-2 rounded-lg border border-white/10">{mobileMenuOpen ? <X className="w-5 h-5" /> : <Menu className="w-5 h-5" />}</button>
          </div>
        </header>

        {/* Mobile Drawer */}
        {mobileMenuOpen && (
          <div className="lg:hidden fixed inset-0 z-40 bg-black/60 backdrop-blur-sm" onClick={() => setMobileMenuOpen(false)}>
            <div className="lg-sidebar text-[#F6F4EF] w-72 h-full p-5 flex flex-col border-e border-white/10" onClick={(e) => e.stopPropagation()}>
              <div className="flex items-center justify-between mb-6">
                <button onClick={() => { setActiveTab('landing'); setMobileMenuOpen(false); }} className="flex items-center gap-2">
                  <ClearARLogo size={30} />
                  <span className="font-bold text-lg">ClearAR</span>
                </button>
                <button onClick={() => setMobileMenuOpen(false)} className="p-1.5 rounded-lg hover:bg-white/10">
                  <X className="w-5 h-5" />
                </button>
              </div>
              <div className="mb-4">
                <label className="block text-[10px] uppercase tracking-wider text-[#9CA8A3] mb-1.5">Workspace</label>
                <div className="flex gap-1.5">
                  <select
                    value={appState.activeWorkspaceId}
                    onChange={(e) => setAppState((prev) => ({ ...prev, activeWorkspaceId: e.target.value }))}
                    className="flex-1 bg-white/[0.06] border border-white/10 rounded-xl px-2.5 py-2 text-xs text-[#F6F4EF] focus:outline-none focus:border-[#C8A971]"
                  >
                    {appState.workspaces.map((ws) => (
                      <option key={ws.id} value={ws.id} className="bg-[#090C0B] text-[#F6F4EF]">{ws.name}</option>
                    ))}
                  </select>
                  <button
                    onClick={() => { setMobileMenuOpen(false); setNewWorkspaceModalOpen(true); }}
                    className="px-2.5 rounded-xl bg-white/[0.08] border border-white/10 text-[#E7CEA0] hover:bg-white/15"
                    title="New workspace"
                  >
                    <Plus className="w-4 h-4" />
                  </button>
                </div>
              </div>
              <nav className="space-y-1 flex-1 overflow-y-auto">
                {navItems.map((item) => {
                  const Icon = item.icon;
                  const active = activeTab === item.id;
                  return (
                    <button
                      key={item.id}
                      onClick={() => { setActiveTab(item.id); setMobileMenuOpen(false); }}
                      className={`w-full flex items-center justify-between px-3 py-2.5 rounded-xl text-sm font-medium transition ${
                        active ? 'bg-[#0D5C46] text-white shadow-inner' : 'text-[#9CA8A3] hover:bg-white/[0.06] hover:text-white'
                      }`}
                    >
                      <span className="flex items-center gap-2.5"><Icon className="w-4 h-4" />{item.label}</span>
                      {item.count > 0 && <span className="text-[11px] font-mono-num px-2 py-0.5 rounded-full bg-[#E7CEA0]/20 text-[#E7CEA0]">{item.count}</span>}
                    </button>
                  );
                })}
              </nav>
              <button
                onClick={() => { setActiveTab('landing'); setMobileMenuOpen(false); }}
                className="mt-4 w-full py-2.5 rounded-xl border border-white/10 text-xs font-semibold text-[#9CA8A3] hover:text-white hover:bg-white/5 transition"
              >
                {t.nav.landing}
              </button>
            </div>
          </div>
        )}

        {/* Floating Translucent Liquid Glass Desktop Sidebar */}
        <aside className="hidden lg:flex lg:flex-col lg:w-64 lg-sidebar text-[#F6F4EF] border-e shrink-0 sticky top-0 h-screen z-20">
          <div className="p-5 border-b border-white/[0.08] flex items-center justify-between">
            <button onClick={() => setActiveTab('landing')} className="flex items-center gap-2.5 text-start">
              <ClearARLogo size={32} />
              <div>
                <div className="font-bold tracking-tight text-sm">ClearAR</div>
                <div className="text-[10px] uppercase tracking-[0.12em] text-[#E7CEA0]">{t.brandSub}</div>
              </div>
            </button>
            <button onClick={() => setTheme((prev) => (prev === 'dark' ? 'light' : 'dark'))} className="p-1.5 rounded-lg border border-white/10 text-[#E7CEA0] hover:bg-white/10 transition" aria-label="Toggle theme">
              {isDark ? <Sun className="w-3.5 h-3.5" /> : <Moon className="w-3.5 h-3.5" />}
            </button>
          </div>

          <div className="px-4 pt-4">
            <label className="block text-[10px] uppercase tracking-[0.12em] text-[#73857E] mb-1.5 font-semibold">Workspace</label>
            <div className="flex gap-1.5">
              <select
                value={appState.activeWorkspaceId}
                onChange={(e) => setAppState((prev) => ({ ...prev, activeWorkspaceId: e.target.value }))}
                className="flex-1 min-w-0 bg-white/[0.06] border border-white/10 rounded-xl px-2.5 py-2 text-xs text-[#F6F4EF] focus:outline-none focus:border-[#C8A971]"
              >
                {appState.workspaces.map((ws) => (
                  <option key={ws.id} value={ws.id} className="bg-[#090C0B] text-[#F6F4EF]">{ws.name}</option>
                ))}
              </select>
              <button
                onClick={() => setNewWorkspaceModalOpen(true)}
                className="px-2.5 rounded-xl bg-white/[0.06] border border-white/10 text-[#E7CEA0] hover:bg-white/15 transition"
                title="Create new client workspace"
              >
                <Plus className="w-4 h-4" />
              </button>
            </div>
          </div>

          <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setActiveTab(item.id)}
                  className={`w-full flex items-center justify-between px-3 py-2.5 rounded-xl text-xs font-semibold transition-all ${
                    active
                      ? 'bg-[#0D5C46] text-white shadow-[inset_0_1px_0_rgba(255,255,255,0.22),0_6px_16px_rgba(13,92,70,0.32)]'
                      : 'text-[#9CA8A3] hover:bg-white/[0.06] hover:text-white'
                  }`}
                >
                  <span className="flex items-center gap-2.5 truncate">
                    <Icon className={`w-4 h-4 shrink-0 ${active ? 'text-[#E7CEA0]' : ''}`} />
                    <span className="truncate">{item.label}</span>
                  </span>
                  {item.count > 0 && (
                    <span className={`text-[10px] font-mono-num px-1.5 py-0.5 rounded-full ${active ? 'bg-[#E7CEA0] text-[#060908] font-bold' : 'bg-white/10 text-[#E7CEA0]'}`}>
                      {item.count}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>

          <div className="p-4 border-t border-white/[0.08] space-y-3">
            <div className="flex items-center justify-between gap-2">
              <LanguageSwitcher lang={lang} setLang={setLang} darkSurface={true} />
              <button
                onClick={() => setActiveTab('landing')}
                className="text-[11px] font-semibold text-[#9CA8A3] hover:text-[#E7CEA0] transition"
              >
                {t.nav.landing}
              </button>
            </div>
            <div className="p-2.5 rounded-xl bg-white/[0.04] border border-white/[0.08] text-[10px] text-[#9CA8A3] flex items-center gap-2">
              <ShieldCheck className="w-3.5 h-3.5 text-[#10B981] shrink-0" />
              <span className="leading-snug">100% browser storage · Zero cloud uploads</span>
            </div>
          </div>
        </aside>

        {/* Main Content Viewport */}
        <main className="flex-1 relative z-10 min-w-0 p-4 sm:p-6 lg:p-8 max-w-[1440px] mx-auto w-full animate-fade-in">
          {/* TAB: EXECUTIVE AR WORKSPACE */}
          {activeTab === 'workspace' && (
            <div className="space-y-6">
              {/* Header Bar */}
              <div className="flex flex-col xl:flex-row xl:items-end justify-between gap-4">
                <div>
                  <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#C8A971]">{t.workspace.eyebrow}</div>
                  <h1 className="text-2xl sm:text-3xl font-bold tracking-tight mt-0.5">{activeWorkspace.name}</h1>
                </div>
                <div className="flex flex-wrap items-center gap-2">
                  <div className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl text-xs ${tWell}`}>
                    <Clock className="w-3.5 h-3.5 text-[#C8A971]" />
                    <input
                      type="date"
                      value={activeWorkspace.refDate}
                      onChange={(e) => updateActiveWorkspace((ws) => ({ ...ws, refDate: e.target.value }))}
                      className="bg-transparent font-mono-num text-xs focus:outline-none"
                      aria-label="Reference date"
                    />
                  </div>
                  <select
                    value={activeWorkspace.currency}
                    onChange={(e) => updateActiveWorkspace((ws) => ({ ...ws, currency: e.target.value }))}
                    className={`px-2.5 py-1.5 rounded-xl text-xs font-mono-num ${tInput}`}
                    aria-label="Currency"
                  >
                    {Object.values(CURRENCIES).map((c) => (
                      <option key={c.code} value={c.code} className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>{c.label}</option>
                    ))}
                  </select>
                  <button onClick={handleDownloadCsvTemplate} className={`px-3 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition hover:border-[#C8A971] ${tCard}`}>
                    <FileSpreadsheet className="w-3.5 h-3.5 text-[#C8A971]" /> {t.workspace.template}
                  </button>
                  <button onClick={() => setCsvModalOpen(true)} className={`px-3 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition hover:border-[#C8A971] ${tCard}`}>
                    <Upload className="w-3.5 h-3.5 text-[#10B981]" /> {t.workspace.importCsv}
                  </button>
                  <button onClick={handleExportLedgerCsv} className={`px-3 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition hover:border-[#C8A971] ${tCard}`}>
                    <Download className="w-3.5 h-3.5 text-[#C8A971]" /> {t.workspace.exportCsv}
                  </button>
                  <button
                    onClick={() => { setEditingInvoice(null); setInvoiceModalOpen(true); }}
                    className="px-4 py-2 rounded-xl bg-[#0D5C46] text-white text-xs font-bold flex items-center gap-1.5 hover:bg-[#10B981] transition shadow-[0_8px_20px_rgba(13,92,70,0.28)]"
                  >
                    <Plus className="w-4 h-4" /> {t.workspace.addInvoice}
                  </button>
                </div>
              </div>

              {/* Sample Data Notice */}
              {kpis.hasSampleData && (
                <div className="rounded-2xl p-4 lg-card-gold flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div className="flex items-start sm:items-center gap-3 text-xs">
                    <Scale className="w-4 h-4 text-[#C8A971] shrink-0 mt-0.5 sm:mt-0" />
                    <div>
                      <span className="font-bold">{t.workspace.sampleBadge}:</span>{' '}
                      <span className={tMuted}>{t.workspace.sampleDesc}</span>
                    </div>
                  </div>
                  <button
                    onClick={() =>
                      setConfirmActionModal({
                        title: t.workspace.clearSample,
                        desc: 'Remove all sample demonstration invoices from this workspace while preserving your custom entries?',
                        onConfirm: () => {
                          updateActiveWorkspace((ws) => ({ ...ws, invoices: ws.invoices.filter((i) => !i.isSample) }));
                          showToast('Sample data cleared');
                        },
                      })
                    }
                    className="px-3 py-1.5 rounded-xl bg-[#090C0B] text-[#E7CEA0] text-[11px] font-bold shrink-0 hover:bg-[#1A2420] transition"
                  >
                    {t.workspace.clearSample}
                  </button>
                </div>
              )}

              {/* 6-Card Liquid Glass KPI Strip */}
              <div className="grid grid-cols-2 md:grid-cols-3 xl:grid-cols-6 gap-3.5">
                {[
                  { label: t.kpi.outstanding, val: kpis.totalOutstanding, fmt: (n) => formatMoneyCompact(n, activeWorkspace.currency, langMeta.locale), icon: DollarSign, cls: tCard },
                  { label: t.kpi.overdue, val: kpis.totalOverdue, fmt: (n) => formatMoneyCompact(n, activeWorkspace.currency, langMeta.locale), icon: AlertTriangle, cls: tCard, sub: `${kpis.overduePercent.toFixed(0)}% AR` },
                  { label: t.kpi.fees, val: kpis.totalLateFees, fmt: (n) => formatMoney(n, activeWorkspace.currency, langMeta.locale), icon: Scale, cls: 'lg-card-gold' },
                  { label: t.kpi.dso, val: kpis.weightedDSO, fmt: (n) => `${Math.round(n)}d`, icon: Clock, cls: tCard },
                  { label: t.kpi.recovery, val: kpis.weightedRecovery, fmt: (n) => formatMoneyCompact(n, activeWorkspace.currency, langMeta.locale), icon: TrendingUp, cls: 'lg-card-emerald' },
                  { label: t.kpi.collected, val: kpis.totalCollected, fmt: (n) => formatMoneyCompact(n, activeWorkspace.currency, langMeta.locale), icon: CheckCircle2, cls: tCard },
                ].map((card, i) => {
                  const Icon = card.icon;
                  return (
                    <div key={i} onMouseMove={handleGlassPointerMove} className={`rounded-2xl p-4 ${card.cls}`}>
                      <div className="flex items-center justify-between gap-2 mb-2">
                        <span className={`text-[10px] font-bold uppercase tracking-wider truncate ${tSubtle}`}>{card.label}</span>
                        <Icon className="w-3.5 h-3.5 text-[#C8A971] shrink-0" />
                      </div>
                      <div className="text-lg sm:text-xl font-bold font-mono-num">
                        <AnimatedNumber value={card.val} formatter={card.fmt} />
                      </div>
                      {card.sub && <div className="text-[10px] font-mono-num text-[#C8A971] mt-1">{card.sub}</div>}
                    </div>
                  );
                })}
              </div>

              {/* Interactive Aging Breakdown Chart */}
              <div className={`rounded-2xl p-5 sm:p-6 ${tCard}`} onMouseMove={handleGlassPointerMove}>
                <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
                  <div>
                    <h2 className="text-base font-bold">{t.workspace.agingTitle}</h2>
                    <p className={`text-xs ${tSubtle}`}>{t.workspace.agingHint}</p>
                  </div>
                  {bucketFilter !== 'all' && (
                    <button onClick={() => setBucketFilter('all')} className="text-xs font-bold text-[#C8A971] hover:underline">
                      Reset filter ({bucketFilter})
                    </button>
                  )}
                </div>

                <div className="h-3.5 rounded-full overflow-hidden flex bg-black/10 dark:bg-white/10 mb-5">
                  {BUCKET_META.map((bm) => {
                    const amt = kpis.buckets[bm.key]?.amount || 0;
                    const pct = kpis.totalOutstanding > 0 ? (amt / kpis.totalOutstanding) * 100 : 0;
                    if (pct <= 0) return null;
                    return (
                      <button
                        key={bm.key}
                        onClick={() => setBucketFilter((prev) => (prev === bm.key ? 'all' : bm.key))}
                        style={{ width: `${pct}%`, backgroundColor: bm.hex }}
                        className="h-full transition-opacity hover:opacity-80"
                        title={`${t.buckets[bm.key]}: ${formatMoneyCompact(amt, activeWorkspace.currency, langMeta.locale)}`}
                      />
                    );
                  })}
                </div>

                <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3">
                  {BUCKET_META.map((bm) => {
                    const data = kpis.buckets[bm.key] || { amount: 0, count: 0 };
                    const active = bucketFilter === bm.key;
                    return (
                      <button
                        key={bm.key}
                        onClick={() => setBucketFilter((prev) => (prev === bm.key ? 'all' : bm.key))}
                        className={`text-start p-3 rounded-xl border transition-all ${active ? 'ring-2 ring-[#C8A971]' : 'hover:-translate-y-0.5'}`}
                        style={{
                          backgroundColor: isDark ? bm.bgDark : bm.bgLight,
                          borderColor: active ? bm.hex : isDark ? 'rgba(255,255,255,0.08)' : 'rgba(12,20,17,0.08)',
                          color: isDark ? bm.textDark : bm.textLight,
                        }}
                      >
                        <div className="flex items-center justify-between text-[11px] font-bold mb-1">
                          <span>{t.buckets[bm.key]}</span>
                          <span className="font-mono-num opacity-75">{data.count}</span>
                        </div>
                        <div className="text-sm sm:text-base font-bold font-mono-num">
                          {formatMoneyCompact(data.amount, activeWorkspace.currency, langMeta.locale)}
                        </div>
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Prioritized Invoice Ledger */}
              <div className={`rounded-2xl p-5 sm:p-6 space-y-4 ${tCard}`}>
                <div className="flex flex-col md:flex-row gap-3">
                  <div className="relative flex-1">
                    <Search className={`w-4 h-4 absolute start-3 top-1/2 -translate-y-1/2 ${tSubtle}`} />
                    <input
                      type="text"
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      placeholder={t.workspace.searchPlaceholder}
                      className={`w-full ps-9 pe-3 py-2 rounded-xl text-xs ${tInput}`}
                    />
                  </div>
                  <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)} className={`px-3 py-2 rounded-xl text-xs ${tInput}`}>
                    <option value="all" className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>All Statuses</option>
                    {STATUS_OPTIONS.map((st) => (
                      <option key={st} value={st} className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>{st}</option>
                    ))}
                  </select>
                  <select value={sortBy} onChange={(e) => setSortBy(e.target.value)} className={`px-3 py-2 rounded-xl text-xs ${tInput}`}>
                    <option value="priority" className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>Sort: Priority Score</option>
                    <option value="amount" className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>Sort: Amount</option>
                    <option value="daysOverdue" className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>Sort: Days Overdue</option>
                    <option value="dueDate" className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>Sort: Due Date</option>
                  </select>
                </div>

                <div className="overflow-x-auto">
                  {filteredInvoices.length === 0 ? (
                    <div className={`py-12 text-center text-xs ${tSubtle}`}>{t.workspace.empty}</div>
                  ) : (
                    <table className="w-full text-xs min-w-[780px] border-collapse">
                      <thead>
                        <tr className={`border-b text-[10px] uppercase tracking-wider ${isDark ? 'border-white/10 text-[#9CA8A3]' : 'border-[#0C1411]/10 text-[#6A7873]'}`}>
                          <th className="py-2.5 pe-3 text-start">Invoice</th>
                          <th className="py-2.5 px-3 text-start">Client</th>
                          <th className="py-2.5 px-3 text-start">Due Date</th>
                          <th className="py-2.5 px-3 text-end">Overdue</th>
                          <th className="py-2.5 px-3 text-end">Principal</th>
                          <th className="py-2.5 px-3 text-end">Late Fee</th>
                          <th className="py-2.5 px-3 text-start">Status</th>
                          <th className="py-2.5 ps-3 text-end">Actions</th>
                        </tr>
                      </thead>
                      <tbody className={`divide-y ${isDark ? 'divide-white/[0.06]' : 'divide-[#0C1411]/[0.06]'}`}>
                        {filteredInvoices.map((inv) => {
                          const bm = BUCKET_META.find((b) => b.key === inv.bucket) || BUCKET_META[0];
                          const maxScore = Math.max(1, ...enrichedInvoices.map((x) => x.priorityScore));
                          const urgencyPct = Math.round((inv.priorityScore / maxScore) * 100);
                          return (
                            <tr key={inv.id} className={`transition ${isDark ? 'hover:bg-white/[0.03]' : 'hover:bg-black/[0.02]'}`}>
                              <td className="py-3 pe-3 font-mono-num font-semibold">
                                <div>{inv.id}</div>
                                <div className="w-16 h-1 rounded-full bg-black/10 dark:bg-white/10 mt-1 overflow-hidden">
                                  <div className="h-full rounded-full" style={{ width: `${urgencyPct}%`, backgroundColor: bm.hex }} />
                                </div>
                              </td>
                              <td className="py-3 px-3">
                                <div className="flex items-center gap-2.5">
                                  <span className="w-7 h-7 rounded-full bg-[#0D5C46]/20 text-[#0D5C46] dark:text-[#E7CEA0] flex items-center justify-center text-[10px] font-bold shrink-0">
                                    {getInitials(inv.clientName)}
                                  </span>
                                  <div className="min-w-0">
                                    <div className="font-semibold truncate">{inv.clientName}</div>
                                    <div className={`text-[10px] truncate max-w-[180px] ${tSubtle}`}>{inv.notes || inv.clientEmail}</div>
                                  </div>
                                </div>
                              </td>
                              <td className="py-3 px-3 font-mono-num whitespace-nowrap">{inv.dueDate}</td>
                              <td className="py-3 px-3 text-end font-mono-num whitespace-nowrap">
                                <span
                                  className="px-2 py-0.5 rounded-full text-[10px] font-bold"
                                  style={{ backgroundColor: isDark ? bm.bgDark : bm.bgLight, color: isDark ? bm.textDark : bm.textLight }}
                                >
                                  {inv.daysOverdue > 0 ? `${inv.daysOverdue}d` : t.buckets.current}
                                </span>
                              </td>
                              <td className="py-3 px-3 text-end font-mono-num font-semibold whitespace-nowrap">
                                {formatMoney(inv.amount, activeWorkspace.currency, langMeta.locale)}
                              </td>
                              <td className="py-3 px-3 text-end font-mono-num text-[#C8A971] whitespace-nowrap">
                                {inv.feeInfo.totalFee > 0 ? formatMoney(inv.feeInfo.totalFee, activeWorkspace.currency, langMeta.locale) : '—'}
                              </td>
                              <td className="py-3 px-3">
                                <select
                                  value={inv.status}
                                  onChange={(e) => handleStatusChange(inv.id, e.target.value)}
                                  className={`px-2 py-1 rounded-lg text-[11px] font-semibold ${tInput}`}
                                >
                                  {STATUS_OPTIONS.map((st) => (
                                    <option key={st} value={st} className={isDark ? 'bg-[#090C0B]' : 'bg-white'}>{st}</option>
                                  ))}
                                </select>
                              </td>
                              <td className="py-3 ps-3 text-end whitespace-nowrap">
                                <div className="inline-flex items-center gap-1">
                                  <button
                                    onClick={() => { setSelectedInvoiceId(inv.id); setStudioStage(Math.min(5, Math.max(1, (inv.stage || 0) + 1))); setActiveTab('studio'); }}
                                    className="px-2.5 py-1.5 rounded-lg bg-[#0D5C46] text-white text-[10px] font-bold hover:bg-[#10B981] transition"
                                  >
                                    {t.workspace.escalate}
                                  </button>
                                  <button
                                    onClick={() => { setEditingInvoice(inv); setInvoiceModalOpen(true); }}
                                    className={`p-1.5 rounded-lg transition hover:text-[#C8A971] ${tMuted}`}
                                    title="Edit invoice"
                                  >
                                    <Edit3 className="w-3.5 h-3.5" />
                                  </button>
                                  <button
                                    onClick={() => handleDeleteInvoice(inv.id)}
                                    className={`p-1.5 rounded-lg transition hover:text-[#8A2230] ${tMuted}`}
                                    title="Delete invoice"
                                  >
                                    <Trash2 className="w-3.5 h-3.5" />
                                  </button>
                                </div>
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  )}
                </div>
              </div>
            </div>
          )}

          {/* TAB: UPGRADE 4 — AI ANALYST & REPORTS STUDIO */}
          {activeTab === 'analyst' && (
            <div className="space-y-6">
              {/* Photographic Header Banner */}
              <div className="relative rounded-2xl overflow-hidden border border-white/10 bg-[#090C0B] text-[#F6F4EF] p-6 sm:p-8">
                <div className="absolute inset-0 opacity-25"><ArchitecturalImage src={PHOTO_URLS.analystBanner} alt="Analytics" className="w-full h-full" overlayClass="bg-gradient-to-r from-[#090C0B] via-[#090C0B]/85 to-[#0E4D3B]/45" /></div>
                <div className="relative flex flex-col lg:flex-row lg:items-center justify-between gap-4">
                  <div className="flex items-start gap-4">
                    <AnalystOrb size={44} thinking={analystThinking} />
                    <div>
                      <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#DFC28D]">{t.analyst.eyebrow}</div>
                      <h1 className="text-2xl sm:text-3xl font-bold tracking-tight">{t.analyst.title}</h1>
                      <p className="text-xs sm:text-sm text-[#B5C0BB] mt-1 max-w-2xl">{t.analyst.subtitle}</p>
                    </div>
                  </div>
                  <div className="flex flex-col items-start lg:items-end gap-2">
                    <div className="inline-flex p-1 rounded-xl bg-white/10 border border-white/15">
                      <button onClick={() => setAnalystEngine('local')} className={`px-3 py-1.5 rounded-lg text-[11px] font-bold transition ${analystEngine === 'local' ? 'bg-[#DFC28D] text-[#090C0B]' : 'text-[#B5C0BB]'}`}>{t.analyst.engineLocal}</button>
                      <button onClick={() => setAnalystEngine('gemini')} className={`px-3 py-1.5 rounded-lg text-[11px] font-bold transition ${analystEngine === 'gemini' ? 'bg-[#0E4D3B] text-white' : 'text-[#B5C0BB]'}`}>{t.analyst.engineAi}</button>
                    </div>
                    <div className="text-[10px] font-mono-num text-[#DFC28D] flex items-center gap-1"><ShieldCheck className="w-3 h-3" /> {analystEngine === 'local' ? t.analyst.privacyLocal : t.analyst.privacyAi}</div>
                  </div>
                </div>
              </div>

              {/* Quick Prompt Cards */}
              <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-2.5">
                {t.analyst.prompts.map((p, idx) => (
                  <button key={idx} onClick={() => runAnalystPrompt(p.q)} className={`text-start p-3 rounded-xl border transition hover:-translate-y-0.5 hover:border-[#C5A265] flex items-center justify-between gap-2 ${tCard}`}>
                    <div>
                      <span className="text-[9px] font-bold uppercase tracking-wider text-[#C5A265]">{p.cat}</span>
                      <div className="text-xs font-semibold mt-0.5">{p.label}</div>
                    </div>
                    <ArrowUpRight className="w-4 h-4 text-[#C5A265] shrink-0" />
                  </button>
                ))}
              </div>

              {/* Split Cockpit: Chat + Report Studio */}
              <div className="grid grid-cols-1 xl:grid-cols-12 gap-6">
                {/* Left: Chat */}
                <div className={`xl:col-span-6 rounded-2xl flex flex-col h-[580px] overflow-hidden ${tCard}`}>
                  <div className={`px-4 py-3 border-b flex items-center justify-between ${isDark ? 'border-white/10' : 'border-[#090C0B]/10'}`}>
                    <span className="text-xs font-mono-num text-[#C5A265]">{enrichedInvoices.length} invoices · {formatMoneyCompact(kpis.totalOverdue, activeWorkspace.currency, langMeta.locale)} overdue</span>
                    <button onClick={() => setChatMessages([])} className={`text-[11px] font-semibold flex items-center gap-1 ${tMuted} hover:text-[#8A2230]`}><Trash2 className="w-3.5 h-3.5" /> {t.analyst.clearChat}</button>
                  </div>
                  <div className="flex-1 overflow-y-auto p-4 space-y-3">
                    {chatMessages.map((msg) => (
                      <div key={msg.id} className={`rounded-2xl p-4 text-xs leading-relaxed animate-fade-in ${msg.role === 'user' ? 'bg-[#0E4D3B] text-white ms-10' : `${tWell} me-4`}`}>
                        {msg.role === 'assistant' && msg.title && (
                          <div className="flex flex-wrap items-center justify-between gap-2 mb-2">
                            <span className="font-bold text-sm">{msg.title}</span>
                            <span className="text-[9px] font-mono-num px-2 py-0.5 rounded-full bg-[#C5A265]/20 text-[#C5A265]">{msg.engineLabel}</span>
                          </div>
                        )}
                        <div className="whitespace-pre-wrap">{msg.summary}</div>
                        {msg.chartType === 'bars' && <MiniAgingBars kpis={kpis} currency={activeWorkspace.currency} locale={langMeta.locale} />}
                        {msg.chartType === 'donut' && <MiniDonutChart kpis={kpis} />}
                        {msg.role === 'assistant' && (msg.rows || []).length > 0 && (
                          <div className="mt-3 flex flex-wrap gap-2">
                            <button onClick={() => setActiveReport(msg)} className="px-3 py-1.5 rounded-lg bg-[#090C0B] text-[#DFC28D] font-bold text-[11px] flex items-center gap-1"><FileText className="w-3 h-3" /> {t.analyst.studioTitle}</button>
                            {(msg.followUps || []).slice(0, 2).map((fu, i) => (
                              <button key={i} onClick={() => runAnalystPrompt(fu)} className={`px-2.5 py-1.5 rounded-lg border text-[10px] font-medium ${isDark ? 'border-white/15 hover:bg-white/5' : 'border-[#090C0B]/15 hover:bg-white'}`}>{fu}</button>
                            ))}
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                  <form onSubmit={(e) => { e.preventDefault(); runAnalystPrompt(analystInput); }} className={`p-3 border-t flex gap-2 ${isDark ? 'border-white/10' : 'border-[#090C0B]/10'}`}>
                    <input type="text" value={analystInput} onChange={(e) => setAnalystInput(e.target.value)} placeholder={t.analyst.placeholder} className={`flex-1 px-3 py-2.5 rounded-xl text-xs focus:outline-none ${tInput}`} />
                    <button type="submit" className="px-4 py-2.5 rounded-xl bg-[#0E4D3B] text-white text-xs font-bold hover:bg-[#177257] flex items-center gap-1.5"><Send className="w-3.5 h-3.5" /> {t.analyst.send}</button>
                  </form>
                </div>

                {/* Right: Report Studio Canvas + Saved Reports */}
                <div className="xl:col-span-6 space-y-4">
                  <div className={`rounded-2xl p-5 min-h-[380px] flex flex-col justify-between ${tCard}`}>
                    {!activeReport ? (
                      <div className="my-auto text-center py-12 px-4">
                        <BarChart3 className="w-10 h-10 text-[#C5A265] mx-auto mb-3 opacity-60" />
                        <p className={`text-xs max-w-sm mx-auto leading-relaxed ${tMuted}`}>{t.analyst.emptyStudio}</p>
                      </div>
                    ) : (
                      <div className="space-y-4">
                        <div className="flex items-start justify-between gap-2">
                          <div>
                            <div className="text-[10px] uppercase tracking-wider font-bold text-[#C5A265]">{t.analyst.studioTitle}</div>
                            <h3 className="text-lg font-bold mt-0.5">{activeReport.title}</h3>
                          </div>
                          <span className="text-[10px] font-mono-num px-2 py-1 rounded bg-[#0E4D3B]/15 text-[#0E4D3B] dark:text-[#DFC28D]">{activeReport.engineLabel}</span>
                        </div>
                        {(activeReport.kpis || []).length > 0 && (
                          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
                            {activeReport.kpis.map((k, i) => (
                              <div key={i} className={`p-2.5 rounded-xl ${tWell}`}>
                                <div className={`text-[9px] uppercase font-bold ${tSubtle}`}>{k.label}</div>
                                <div className="text-xs sm:text-sm font-bold font-mono-num mt-0.5">{k.value}</div>
                              </div>
                            ))}
                          </div>
                        )}
                        <p className="text-xs whitespace-pre-wrap leading-relaxed">{activeReport.summary}</p>
                        {(activeReport.rows || []).length > 0 && (
                          <div className="overflow-x-auto rounded-xl border border-black/10 dark:border-white/10">
                            <table className="w-full text-[11px] font-mono-num">
                              <thead className={isDark ? 'bg-[#0B100E]' : 'bg-[#F6F4EF]'}>
                                <tr><th className="p-2 text-start">Invoice</th><th className="p-2 text-start">Client</th><th className="p-2 text-end">Days</th><th className="p-2 text-end">Principal</th></tr>
                              </thead>
                              <tbody className="divide-y divide-black/5 dark:divide-white/5">
                                {activeReport.rows.map((r) => (
                                  <tr key={r.id} onClick={() => { setSelectedInvoiceId(r.id); setActiveTab('studio'); }} className="cursor-pointer hover:bg-[#C5A265]/10">
                                    <td className="p-2 font-semibold text-[#C5A265]">{r.id}</td>
                                    <td className="p-2">{r.clientName}</td>
                                    <td className="p-2 text-end">{r.daysOverdue}d</td>
                                    <td className="p-2 text-end font-semibold">{formatMoney(r.amount, activeWorkspace.currency, langMeta.locale)}</td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </div>
                        )}
                        <div className="flex flex-wrap gap-2 pt-2">
                          <button onClick={() => handleExportReportHtml(activeReport)} className="px-3 py-1.5 rounded-lg bg-[#090C0B] text-[#DFC28D] text-[11px] font-bold flex items-center gap-1"><Printer className="w-3 h-3" /> {t.analyst.exportHtml}</button>
                          <button onClick={() => handleExportReportMd(activeReport)} className="px-3 py-1.5 rounded-lg bg-[#0E4D3B] text-white text-[11px] font-bold flex items-center gap-1"><FileCode className="w-3 h-3" /> {t.analyst.exportMd}</button>
                          <button onClick={() => handleExportReportCsv(activeReport)} className={`px-3 py-1.5 rounded-lg border text-[11px] font-semibold flex items-center gap-1 ${isDark ? 'border-white/15' : 'border-[#090C0B]/15'}`}><FileDown className="w-3 h-3" /> {t.analyst.exportCsv}</button>
                          <button onClick={() => handleCopy(`${activeReport.title}\n\n${activeReport.summary}`, 'Report copied')} className={`px-3 py-1.5 rounded-lg border text-[11px] font-semibold flex items-center gap-1 ${isDark ? 'border-white/15' : 'border-[#090C0B]/15'}`}><Copy className="w-3 h-3" /> {t.analyst.copyReport}</button>
                          <button onClick={() => handleSaveReport(activeReport)} className="px-3 py-1.5 rounded-lg bg-[#C5A265] text-[#090C0B] text-[11px] font-bold flex items-center gap-1"><Bookmark className="w-3 h-3" /> {t.analyst.saveReport}</button>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Saved Reports Library */}
                  <div className={`rounded-2xl p-5 ${tCard}`}>
                    <h3 className="text-sm font-bold mb-3 flex items-center gap-2"><Bookmark className="w-4 h-4 text-[#C5A265]" /> {t.analyst.savedTitle} ({savedReports.length})</h3>
                    {savedReports.length === 0 ? (
                      <p className={`text-xs ${tSubtle}`}>{t.analyst.noSaved}</p>
                    ) : (
                      <div className="space-y-2 max-h-40 overflow-y-auto">
                        {savedReports.map((rep) => (
                          <div key={rep.savedId} className={`p-2.5 rounded-xl flex items-center justify-between text-xs ${tWell}`}>
                            <button onClick={() => setActiveReport(rep)} className="font-semibold text-start hover:text-[#C5A265] truncate pe-2">{rep.title}</button>
                            <div className="flex items-center gap-2 shrink-0">
                              <span className={`text-[10px] font-mono-num ${tSubtle}`}>{new Date(rep.savedAt).toLocaleDateString()}</span>
                              <button onClick={() => setSavedReports((prev) => prev.filter((r) => r.savedId !== rep.savedId))} className="text-[#8A2230]"><Trash2 className="w-3.5 h-3.5" /></button>
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* TAB: ESCALATION STUDIO */}
          {activeTab === 'studio' && (
            <div className="space-y-6">
              <div className="relative rounded-2xl overflow-hidden bg-[#090C0B] text-[#F6F4EF] p-6">
                <div className="absolute inset-0 opacity-20"><ArchitecturalImage src={PHOTO_URLS.studioBanner} alt="Escalation Studio" className="w-full h-full" overlayClass="bg-gradient-to-r from-[#090C0B] via-[#090C0B]/85 to-transparent" /></div>
                <div className="relative">
                  <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#DFC28D]">Executive Correspondence</div>
                  <h1 className="text-2xl sm:text-3xl font-bold mt-0.5">{t.nav.studio}</h1>
                </div>
              </div>

              {selectedInvoice && (
                <div className="grid grid-cols-1 xl:grid-cols-12 gap-6">
                  <div className="xl:col-span-4 space-y-4">
                    <div className={`rounded-2xl p-4 space-y-2 ${tCard}`}>
                      {ESCALATION_STAGES.map((st) => (
                        <button key={st.num} onClick={() => setStudioStage(st.num)} className={`w-full flex items-center gap-3 p-2.5 rounded-xl text-start border transition ${studioStage === st.num ? 'border-[#C5A265] bg-[#C5A265]/10' : 'border-transparent hover:bg-black/5'}`}>
                          <span className={`w-6 h-6 rounded-full flex items-center justify-center text-[11px] font-mono-num font-bold ${studioStage === st.num ? 'bg-[#C5A265] text-[#090C0B]' : 'bg-black/10 dark:bg-white/10'}`}>{st.num}</span>
                          <div><div className="text-xs font-bold">{st.title}</div><div className={`text-[10px] ${tSubtle}`}>{st.desc}</div></div>
                        </button>
                      ))}
                    </div>
                    <div className={`rounded-2xl p-4 ${tCard}`}>
                      <div className={`grid grid-cols-3 gap-1 p-1 rounded-xl ${tWell}`}>
                        {['Diplomatic', 'Direct', 'Firm'].map((tone) => (
                          <button key={tone} onClick={() => setStudioTone(tone)} className={`py-1.5 rounded-lg text-[11px] font-bold ${studioTone === tone ? 'bg-[#090C0B] text-[#DFC28D]' : tMuted}`}>{tone}</button>
                        ))}
                      </div>
                    </div>
                  </div>
                  <div className={`xl:col-span-8 rounded-2xl p-6 space-y-4 ${tCard}`}>
                    <div className="flex flex-wrap gap-2">
                      {[{ id: 'email', label: 'Email', icon: Mail }, { id: 'sms', label: 'SMS', icon: MessageSquare }, { id: 'call', label: 'Call Script', icon: Phone }, { id: 'log', label: `Audit (${(selectedInvoice.history || []).length})`, icon: Activity }].map((tab) => {
                        const Icon = tab.icon;
                        return <button key={tab.id} onClick={() => setStudioTab(tab.id)} className={`px-3 py-1.5 rounded-xl text-xs font-semibold flex items-center gap-1.5 ${studioTab === tab.id ? 'bg-[#0E4D3B] text-white' : tWell}`}><Icon className="w-3.5 h-3.5" /> {tab.label}</button>;
                      })}
                    </div>
                    {studioTab === 'email' && studioContent && (
                      <>
                        <div className={`p-3 rounded-xl text-xs font-semibold ${tWell}`}>{studioContent.subject}</div>
                        <textarea readOnly rows={11} value={studioContent.body} className={`w-full p-4 rounded-xl text-xs font-mono-num leading-relaxed ${tWell}`} />
                        <div className="flex flex-wrap gap-2">
                          <button onClick={() => handleCopy(`${studioContent.subject}\n\n${studioContent.body}`, 'Email copied')} className="px-4 py-2 rounded-xl bg-[#090C0B] text-[#DFC28D] text-xs font-bold flex items-center gap-1.5"><Copy className="w-3.5 h-3.5" /> Copy</button>
                          <a href={`mailto:${encodeURIComponent(selectedInvoice.clientEmail || '')}?subject=${encodeURIComponent(studioContent.subject)}&body=${encodeURIComponent(studioContent.body)}`} className={`px-4 py-2 rounded-xl border text-xs font-semibold flex items-center gap-1.5 ${isDark ? 'border-white/15' : 'border-[#090C0B]/15'}`}><Mail className="w-3.5 h-3.5" /> Mailto</a>
                          <button onClick={() => handleLogFollowUp('Email')} className="px-4 py-2 rounded-xl bg-[#0E4D3B] text-white text-xs font-bold flex items-center gap-1.5"><CheckCircle2 className="w-3.5 h-3.5" /> Log</button>
                          <button onClick={() => downloadBlob(generatePrintableDemandHtml({ invoice: selectedInvoice, daysOverdue: selectedInvoice.daysOverdue, feeInfo: selectedInvoice.feeInfo, sender: activeWorkspace.sender, currency: activeWorkspace.currency, locale: langMeta.locale, stageContent: studioContent, refDate: activeWorkspace.refDate }), `ClearAR-Demand-${selectedInvoice.id}.html`, 'text/html;charset=utf-8;')} className="px-4 py-2 rounded-xl bg-[#C5A265] text-[#090C0B] text-xs font-bold flex items-center gap-1.5"><Printer className="w-3.5 h-3.5" /> HTML Demand</button>
                        </div>
                      </>
                    )}
                    {studioTab === 'sms' && <div className={`p-4 rounded-xl text-sm ${tWell}`}>Hi {selectedInvoice.contactName || selectedInvoice.clientName} — brief note regarding Invoice {selectedInvoice.id} ({formatMoney(selectedInvoice.feeInfo.totalDue, activeWorkspace.currency, langMeta.locale)}). Pay link: {activeWorkspace.sender.paymentLink}</div>}
                    {studioTab === 'call' && (
                      <div className="space-y-3">
                        <div className={`p-4 rounded-xl text-xs leading-relaxed ${tWell}`}>“Hi {selectedInvoice.contactName || selectedInvoice.clientName}, calling regarding Invoice {selectedInvoice.id} ({formatMoney(selectedInvoice.amount, activeWorkspace.currency, langMeta.locale)}), currently {selectedInvoice.daysOverdue}d past due. Can we confirm settlement today?”</div>
                        {OBJECTIONS.map((o) => (
                          <div key={o.id} className={`rounded-xl border ${isDark ? 'border-white/10' : 'border-[#090C0B]/10'}`}>
                            <button onClick={() => setOpenObjection(openObjection === o.id ? null : o.id)} className="w-full px-4 py-2.5 text-start text-xs font-bold flex justify-between">{o.title}<ChevronDown className="w-4 h-4" /></button>
                            {openObjection === o.id && <div className={`px-4 pb-3 text-xs ${tMuted}`}>{o.reply}</div>}
                          </div>
                        ))}
                      </div>
                    )}
                    {studioTab === 'log' && (
                      <div className="space-y-2">
                        {(selectedInvoice.history || []).length === 0 ? <p className={`text-xs ${tSubtle}`}>No logs recorded yet.</p> : selectedInvoice.history.map((h, i) => <div key={i} className={`p-3 rounded-xl text-xs flex justify-between ${tWell}`}><span>Stage {h.stage} · {h.channel}</span><span className="font-mono-num opacity-70">{new Date(h.timestamp).toLocaleString()}</span></div>)}
                      </div>
                    )}
                  </div>
                </div>
              )}
            </div>
          )}

          {/* TAB: PRICING */}
          {activeTab === 'pricing' && (
            <div className="space-y-8">
              <div className="text-center max-w-2xl mx-auto">
                <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#C5A265] mb-2">{t.pricing.eyebrow}</div>
                <h1 className="text-3xl sm:text-4xl font-bold tracking-tight">{t.pricing.title}</h1>
                <p className={`text-sm mt-2 ${tMuted}`}>{t.pricing.subtitle}</p>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-5">
                {PRICING_TIERS.map((tier) => (
                  <div key={tier.id} className={`rounded-2xl p-6 flex flex-col ${tier.recommended ? 'bg-[#090C0B] text-[#F6F4EF] border border-[#C5A265] shadow-2xl' : tCard}`}>
                    <span className={`self-start text-[10px] font-bold uppercase px-2.5 py-1 rounded-full mb-3 ${tier.recommended ? 'bg-[#C5A265] text-[#090C0B]' : tWell}`}>{tier.badge}</span>
                    <h3 className="text-lg font-bold">{tier.name}</h3>
                    <div className="mt-2 flex items-baseline gap-1.5"><span className="text-3xl font-bold font-mono-num">${tier.price}</span><span className="text-xs opacity-60">{tier.period}</span></div>
                    <p className="text-xs opacity-75 mt-2 leading-relaxed">{tier.desc}</p>
                    <ul className="mt-5 space-y-2 text-xs flex-1">{tier.features.map((f, i) => <li key={i} className="flex gap-2"><Check className="w-4 h-4 text-[#DFC28D] shrink-0" /><span>{f}</span></li>)}</ul>
                    <button onClick={() => (!tier.isPaid ? setActiveTab('workspace') : setCheckoutModalTier(tier))} className={`mt-6 w-full py-2.5 rounded-xl text-xs font-bold ${tier.recommended ? 'bg-[#DFC28D] text-[#090C0B]' : 'bg-[#0E4D3B] text-white'}`}>{tier.cta}</button>
                  </div>
                ))}
              </div>
              <div className={`rounded-2xl p-6 ${tCard}`}>
                <h3 className="font-bold mb-3">{t.pricing.faqTitle}</h3>
                {FAQ_ITEMS.map((item, idx) => (
                  <div key={idx} className="border-b last:border-0 border-black/10 dark:border-white/10 py-2">
                    <button onClick={() => setOpenFaq(openFaq === idx ? null : idx)} className="w-full text-start text-xs font-bold flex justify-between">{item.q}<ChevronDown className="w-4 h-4" /></button>
                    {openFaq === idx && <p className={`text-xs mt-1.5 ${tMuted}`}>{item.a}</p>}
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* TAB: DOCS */}
          {activeTab === 'docs' && (
            <div className="space-y-6">
              <div className="relative rounded-2xl overflow-hidden bg-[#090C0B] text-[#F6F4EF] p-6">
                <div className="absolute inset-0 opacity-20"><ArchitecturalImage src={PHOTO_URLS.docsBanner} alt="Docs" className="w-full h-full" overlayClass="bg-gradient-to-r from-[#090C0B] to-transparent" /></div>
                <div className="relative">
                  <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#DFC28D]">{t.docs.eyebrow}</div>
                  <h1 className="text-2xl sm:text-3xl font-bold mt-0.5">{t.docs.title}</h1>
                </div>
              </div>
              <div className={`rounded-2xl p-6 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3 ${tCard}`}>
                {onboardingSteps.map((s, i) => (
                  <div key={i} className={`p-3 rounded-xl flex items-center gap-2 text-xs ${tWell}`}>
                    <CheckCircle2 className={`w-4 h-4 ${s.done ? 'text-[#0E4D3B]' : 'opacity-40'}`} />
                    <span className={s.done ? 'font-semibold' : tMuted}>{s.label}</span>
                  </div>
                ))}
              </div>
              <div className={`rounded-2xl p-6 ${tCard}`}>
                <h2 className="text-base font-bold mb-2">{t.docs.formula}</h2>
                <div className="bg-[#090C0B] text-[#DFC28D] font-mono-num text-xs p-4 rounded-xl">Total Due = Principal + (Principal × (APR / 100) × (max(0, DaysOverdue − Grace) / 365)) + FlatFee</div>
              </div>
            </div>
          )}

          {/* TAB: SETTINGS */}
          {activeTab === 'settings' && (
            <div className="space-y-6">
              <div>
                <div className="text-[11px] font-bold uppercase tracking-[0.14em] text-[#C8A971]">{t.settings.eyebrow}</div>
                <h1 className="text-2xl sm:text-3xl font-bold mt-0.5">{t.settings.title}</h1>
              </div>

              {/* Liquid Glass Studio Controls */}
              <div className={`rounded-2xl p-6 ${tCard}`} onMouseMove={handleGlassPointerMove}>
                <h2 className="text-base font-bold mb-4 flex items-center gap-2"><SlidersHorizontal className="w-4 h-4 text-[#C8A971]" /> Appearance & Liquid Glass Studio</h2>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-xs">
                  <div>
                    <div className={`font-semibold mb-2 ${tSubtle}`}>Theme Surface</div>
                    <div className={`grid grid-cols-2 gap-1 p-1 rounded-xl ${tWell}`}>
                      <button onClick={() => setTheme('light')} className={`py-2 rounded-lg font-bold transition ${!isDark ? 'bg-white text-[#0C1411] shadow' : tMuted}`}>Alabaster</button>
                      <button onClick={() => setTheme('dark')} className={`py-2 rounded-lg font-bold transition ${isDark ? 'bg-[#060908] text-[#E7CEA0] shadow' : tMuted}`}>Obsidian</button>
                    </div>
                  </div>
                  <div>
                    <div className={`font-semibold mb-2 ${tSubtle}`}>Glass Intensity</div>
                    <div className={`grid grid-cols-3 gap-1 p-1 rounded-xl ${tWell}`}>
                      {Object.entries(GLASS_PRESETS).map(([key, preset]) => (
                        <button
                          key={key}
                          onClick={() => setGlassIntensity(key)}
                          className={`py-2 rounded-lg font-bold text-[11px] transition ${glassIntensity === key ? 'bg-[#0D5C46] text-white shadow' : tMuted}`}
                        >
                          {preset.label.split(' ')[0]}
                        </button>
                      ))}
                    </div>
                  </div>
                  <div>
                    <div className={`font-semibold mb-2 ${tSubtle}`}>Accessibility</div>
                    <button
                      onClick={() => setReducedMotion((v) => !v)}
                      className={`w-full py-2.5 px-3 rounded-xl font-bold border transition flex items-center justify-between ${reducedMotion ? 'bg-[#C8A971]/25 border-[#C8A971] text-[#C8A971]' : `${tWell}`}`}
                    >
                      <span>Reduced Motion / Flat Glass</span>
                      <span>{reducedMotion ? 'ON' : 'OFF'}</span>
                    </button>
                  </div>
                </div>
              </div>

              <div className={`rounded-2xl p-6 grid grid-cols-1 md:grid-cols-2 gap-4 text-xs ${tCard}`}>
                <h2 className="md:col-span-2 text-base font-bold">{t.settings.sender}</h2>
                {[{ key: 'businessName', label: 'Company Name' }, { key: 'contactName', label: 'Contact Name' }, { key: 'email', label: 'Reply-To Email' }, { key: 'paymentLink', label: 'Default Payment Link' }, { key: 'address', label: 'Business Address' }, { key: 'wireInstructions', label: 'ACH / Wire Instructions' }].map((f) => (
                  <div key={f.key}>
                    <label className={`block font-semibold mb-1 ${tSubtle}`}>{f.label}</label>
                    <input type="text" value={activeWorkspace.sender[f.key] || ''} onChange={(e) => updateActiveWorkspace((ws) => ({ ...ws, sender: { ...ws.sender, [f.key]: e.target.value } }))} className={`w-full px-3 py-2 rounded-xl ${tInput}`} />
                  </div>
                ))}
              </div>

              <div className={`rounded-2xl p-6 grid grid-cols-1 sm:grid-cols-3 gap-4 text-xs ${tCard}`}>
                <h2 className="sm:col-span-3 text-base font-bold">{t.settings.lateFee}</h2>
                <div>
                  <label className={`block font-semibold mb-1 ${tSubtle}`}>Annual Interest Rate (APR %)</label>
                  <input type="number" min="0" max="50" step="0.5" value={activeWorkspace.sender.annualInterestRate} onChange={(e) => updateActiveWorkspace((ws) => ({ ...ws, sender: { ...ws.sender, annualInterestRate: Number(e.target.value) || 0 } }))} className={`w-full px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
                </div>
                <div>
                  <label className={`block font-semibold mb-1 ${tSubtle}`}>Flat Late Fee</label>
                  <input type="number" min="0" step="1" value={activeWorkspace.sender.flatLateFee} onChange={(e) => updateActiveWorkspace((ws) => ({ ...ws, sender: { ...ws.sender, flatLateFee: Number(e.target.value) || 0 } }))} className={`w-full px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
                </div>
                <div>
                  <label className={`block font-semibold mb-1 ${tSubtle}`}>Grace Period (Days)</label>
                  <input type="number" min="0" max="60" step="1" value={activeWorkspace.sender.gracePeriodDays} onChange={(e) => updateActiveWorkspace((ws) => ({ ...ws, sender: { ...ws.sender, gracePeriodDays: Number(e.target.value) || 0 } }))} className={`w-full px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
                </div>
              </div>

              <div className={`rounded-2xl p-6 ${tCard}`}>
                <h2 className="text-base font-bold mb-3">{t.settings.payment}</h2>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-xs">
                  {[{ key: 'solo', label: 'Solo ($79) URL' }, { key: 'agency', label: 'Agency ($199) URL' }, { key: 'firm', label: 'Firm ($499) URL' }].map((item) => (
                    <div key={item.key}>
                      <label className={`block font-semibold mb-1 ${tSubtle}`}>{item.label}</label>
                      <input type="url" placeholder="https://buy.stripe.com/..." value={appState.checkoutUrls[item.key] || ''} onChange={(e) => setAppState((prev) => ({ ...prev, checkoutUrls: { ...prev.checkoutUrls, [item.key]: e.target.value } }))} className={`w-full px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
                    </div>
                  ))}
                </div>
              </div>

              <div className={`rounded-2xl p-6 space-y-3 ${tCard}`}>
                <h2 className="text-base font-bold">{t.settings.portability}</h2>
                <div className="flex flex-wrap gap-2">
                  <button onClick={() => { downloadBlob(JSON.stringify(appState, null, 2), 'clearar-backup.json', 'application/json'); showToast('Backup exported'); }} className="px-4 py-2 rounded-xl bg-[#0D5C46] text-white text-xs font-bold">Export JSON Backup</button>
                  <button onClick={() => updateActiveWorkspace((ws) => ({ ...ws, invoices: DEFAULT_SAMPLE_INVOICES }))} className="px-4 py-2 rounded-xl bg-[#C8A971]/20 text-[#C8A971] text-xs font-bold">Restore Sample Data</button>
                  <button
                    onClick={() =>
                      setConfirmActionModal({
                        title: 'Reset All Local Data?',
                        desc: 'This restores the workspace to its default state and clears local event logs.',
                        onConfirm: () => {
                          setAppState({
                            workspaces: [{ id: 'ws-default', name: 'Northwind Studio', currency: 'USD', refDate: DEFAULT_REF_DATE, sender: { ...DEFAULT_SENDER }, invoices: DEFAULT_SAMPLE_INVOICES }],
                            activeWorkspaceId: 'ws-default',
                            checkoutUrls: { ...DEFAULT_CHECKOUT_URLS },
                          });
                          setAnalyticsEvents([]);
                          safeSetStorage(ANALYTICS_KEY, []);
                          showToast('Workspace reset to defaults');
                        },
                      })
                    }
                    className="px-4 py-2 rounded-xl bg-[#8A2230]/20 text-[#EA8C99] text-xs font-bold"
                  >
                    Reset Defaults
                  </button>
                </div>
              </div>

              <div className={`rounded-2xl p-6 ${tCard}`}>
                <h2 className="text-base font-bold mb-3 flex items-center gap-2"><Activity className="w-4 h-4 text-[#C8A971]" /> {t.settings.analytics} ({analyticsEvents.length})</h2>
                {analyticsEvents.length === 0 ? (
                  <p className={`text-xs ${tSubtle}`}>No local events logged yet.</p>
                ) : (
                  <div className="max-h-48 overflow-y-auto space-y-1.5 text-xs font-mono-num">
                    {analyticsEvents.slice(0, 20).map((evt) => (
                      <div key={evt.id} className={`p-2 rounded-lg flex items-center justify-between gap-3 ${tWell}`}>
                        <span className="truncate"><strong className="text-[#C8A971]">{evt.event}</strong> — {evt.detail}</span>
                        <span className={`text-[10px] shrink-0 ${tSubtle}`}>{new Date(evt.timestamp).toLocaleTimeString()}</span>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}

          <footer className={`mt-12 pt-5 border-t text-center text-[11px] ${isDark ? 'border-white/[0.08] text-[#6D7D77]' : 'border-[#090C0B]/[0.08] text-[#7A8782]'}`}>
            ClearAR · Strictly local-first browser software. Operational templates and late-fee calculations do not constitute legal advice.
          </footer>
        </main>

        {floatingCopilot}

        {/* Modals */}
        {invoiceModalOpen && (
          <InvoiceModal isDark={isDark} tInput={tInput} invoice={editingInvoice} onClose={() => { setInvoiceModalOpen(false); setEditingInvoice(null); }} onSave={(data) => {
            if (editingInvoice) updateActiveWorkspace((ws) => ({ ...ws, invoices: ws.invoices.map((i) => (i.id === editingInvoice.id ? { ...i, ...data } : i)) }));
            else updateActiveWorkspace((ws) => ({ ...ws, invoices: [{ ...data, history: [], stage: 0, isSample: false }, ...ws.invoices] }));
            setInvoiceModalOpen(false); setEditingInvoice(null); showToast('Invoice saved');
          }} />
        )}

        {csvModalOpen && (
          <CsvImportModal isDark={isDark} tInput={tInput} onClose={() => setCsvModalOpen(false)} onImport={(rows) => { updateActiveWorkspace((ws) => ({ ...ws, invoices: [...rows, ...ws.invoices] })); setCsvModalOpen(false); showToast(`Imported ${rows.length} invoices`); }} />
        )}

        {checkoutModalTier && (
          <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4" onClick={() => setCheckoutModalTier(null)}>
            <div className={`rounded-2xl max-w-md w-full p-6 shadow-2xl ${tCard}`} onClick={(e) => e.stopPropagation()}>
              <h3 className="text-lg font-bold mb-1">{checkoutModalTier.name} License — ${checkoutModalTier.price}</h3>
              {isSafeHttpsUrl(appState.checkoutUrls[checkoutModalTier.checkoutKey]) ? (
                <a href={appState.checkoutUrls[checkoutModalTier.checkoutKey]} target="_blank" rel="noopener noreferrer" className="mt-4 w-full py-3 rounded-xl bg-[#0E4D3B] text-white text-xs font-bold flex items-center justify-center gap-2">Proceed to Checkout <ExternalLink className="w-4 h-4" /></a>
              ) : (
                <div className="mt-3 text-xs space-y-3">
                  <p className={tMuted}>Checkout URL not connected yet. Configure a verified <code>https://</code> Stripe or Lemon Squeezy URL in Settings.</p>
                  <button onClick={() => { setCheckoutModalTier(null); setActiveTab('settings'); }} className="px-4 py-2 rounded-xl bg-[#090C0B] text-[#DFC28D] font-bold">Open Settings</button>
                </div>
              )}
            </div>
          </div>
        )}

        {newWorkspaceModalOpen && (
          <div className="fixed inset-0 z-50 bg-black/60 flex items-center justify-center p-4" onClick={() => setNewWorkspaceModalOpen(false)}>
            <form onSubmit={(e) => { e.preventDefault(); if (!newWorkspaceName.trim()) return; const id = `ws-${Date.now()}`; setAppState((prev) => ({ ...prev, workspaces: [...prev.workspaces, { id, name: newWorkspaceName.trim(), currency: activeWorkspace.currency, refDate: DEFAULT_REF_DATE, sender: { ...activeWorkspace.sender }, invoices: [] }], activeWorkspaceId: id })); setNewWorkspaceName(''); setNewWorkspaceModalOpen(false); }} className={`rounded-2xl max-w-sm w-full p-6 space-y-3 ${tCard}`} onClick={(e) => e.stopPropagation()}>
              <h3 className="font-bold">New Client Workspace</h3>
              <input type="text" required value={newWorkspaceName} onChange={(e) => setNewWorkspaceName(e.target.value)} placeholder="Workspace name" className={`w-full px-3 py-2 rounded-xl text-xs ${tInput}`} />
              <div className="flex justify-end gap-2"><button type="button" onClick={() => setNewWorkspaceModalOpen(false)} className="text-xs px-3 py-1.5">Cancel</button><button type="submit" className="px-4 py-1.5 rounded-xl bg-[#0E4D3B] text-white text-xs font-bold">Create</button></div>
            </form>
          </div>
        )}

        {confirmActionModal && (
          <div className="fixed inset-0 z-50 bg-black/60 flex items-center justify-center p-4" onClick={() => setConfirmActionModal(null)}>
            <div className={`rounded-2xl max-w-sm w-full p-6 space-y-4 ${tCard}`} onClick={(e) => e.stopPropagation()}>
              <h3 className="font-bold">{confirmActionModal.title}</h3>
              <p className={`text-xs ${tMuted}`}>{confirmActionModal.desc}</p>
              <div className="flex justify-end gap-2"><button onClick={() => setConfirmActionModal(null)} className="text-xs px-3 py-1.5">Cancel</button><button onClick={() => { confirmActionModal.onConfirm(); setConfirmActionModal(null); }} className="px-4 py-1.5 rounded-xl bg-[#8A2230] text-white text-xs font-bold">Confirm</button></div>
            </div>
          </div>
        )}

        {toast && (
          <div className="fixed bottom-5 start-5 z-50 bg-[#090C0B] text-[#F6F4EF] border border-[#C5A265]/45 px-4 py-2.5 rounded-xl shadow-2xl text-xs font-semibold flex items-center gap-2 animate-fade-in">
            <CheckCircle2 className="w-4 h-4 text-[#DFC28D]" /> {toast.message}
          </div>
        )}
      </div>
    </WorkspaceErrorBoundary>
  );
}

// ============================================================================
// MODAL SUB-COMPONENTS
// ============================================================================
function InvoiceModal({ isDark, tInput, invoice, onClose, onSave }) {
  const [form, setForm] = useState({
    id: invoice?.id || `INV-2026-${Math.floor(300 + Math.random() * 699)}`,
    clientName: invoice?.clientName || '',
    clientEmail: invoice?.clientEmail || '',
    contactName: invoice?.contactName || '',
    dueDate: invoice?.dueDate || '2026-12-01',
    amount: invoice?.amount ?? '',
    status: invoice?.status || 'Open',
    notes: invoice?.notes || '',
  });
  return (
    <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4" onClick={onClose}>
      <form onSubmit={(e) => { e.preventDefault(); const amt = Number(form.amount); if (form.id && form.clientName && amt > 0) onSave({ ...form, amount: amt }); }} className={`rounded-2xl max-w-lg w-full p-6 shadow-2xl space-y-4 ${isDark ? 'bg-[#101513] border border-white/10 text-[#F6F4EF]' : 'bg-white border border-[#090C0B]/10 text-[#090C0B]'}`} onClick={(e) => e.stopPropagation()}>
        <div className="flex justify-between items-center"><h3 className="text-lg font-bold">{invoice ? 'Edit Invoice' : 'Add Invoice'}</h3><button type="button" onClick={onClose}><X className="w-5 h-5" /></button></div>
        <div className="grid grid-cols-2 gap-3 text-xs">
          <input type="text" required placeholder="Invoice ID" value={form.id} onChange={(e) => setForm({ ...form, id: e.target.value })} className={`px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
          <input type="number" step="0.01" required placeholder="Amount" value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })} className={`px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
          <input type="text" required placeholder="Client Name" value={form.clientName} onChange={(e) => setForm({ ...form, clientName: e.target.value })} className={`px-3 py-2 rounded-xl ${tInput}`} />
          <input type="date" required value={form.dueDate} onChange={(e) => setForm({ ...form, dueDate: e.target.value })} className={`px-3 py-2 rounded-xl font-mono-num ${tInput}`} />
          <input type="email" placeholder="Client Email" value={form.clientEmail} onChange={(e) => setForm({ ...form, clientEmail: e.target.value })} className={`px-3 py-2 rounded-xl col-span-2 ${tInput}`} />
        </div>
        <div className="flex justify-end gap-2"><button type="button" onClick={onClose} className="px-4 py-2 text-xs">Cancel</button><button type="submit" className="px-5 py-2 rounded-xl bg-[#0E4D3B] text-white text-xs font-bold">Save</button></div>
      </form>
    </div>
  );
}

function CsvImportModal({ isDark, tInput, onClose, onImport }) {
  const [rawText, setRawText] = useState('');
  const rows = parseCSV(rawText);
  const validRows = rows.length > 1 ? rows.slice(1).map((r, i) => ({ id: r[0] || `CSV-${i + 1}`, clientName: r[1] || 'Client', clientEmail: r[2] || '', contactName: r[3] || '', dueDate: r[4] || '2026-12-01', amount: parseFloat((r[5] || '0').replace(/[^0-9.-]/g, '')) || 0, notes: r[6] || '', status: 'Open', stage: 0, history: [], isSample: false })).filter((x) => x.amount > 0) : [];
  return (
    <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4" onClick={onClose}>
      <div className={`rounded-2xl max-w-lg w-full p-6 shadow-2xl space-y-4 ${isDark ? 'bg-[#101513] border border-white/10 text-[#F6F4EF]' : 'bg-white border border-[#090C0B]/10 text-[#090C0B]'}`} onClick={(e) => e.stopPropagation()}>
        <div className="flex justify-between items-center"><h3 className="text-lg font-bold">RFC-4180 CSV Importer</h3><button onClick={onClose}><X className="w-5 h-5" /></button></div>
        <textarea rows={5} value={rawText} onChange={(e) => setRawText(e.target.value)} placeholder="Paste CSV rows (ID, Client, Email, Contact, DueDate, Amount, Notes)..." className={`w-full p-3 rounded-xl text-xs font-mono-num ${tInput}`} />
        <div className="flex justify-between items-center text-xs">
          <span className="font-mono-num">{validRows.length} valid rows detected</span>
          <button disabled={validRows.length === 0} onClick={() => onImport(validRows)} className="px-4 py-2 rounded-xl bg-[#0E4D3B] text-white font-bold disabled:opacity-40">Import {validRows.length}</button>
        </div>
      </div>
    </div>
  );
}