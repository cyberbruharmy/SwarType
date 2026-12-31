/** Shared with the voice keyboard: keep in sync with `KeyboardTheme.kt`. */
export interface Palette {
  background: string;
  surface: string;
  sunken: string;
  border: string;
  text: string;
  textMuted: string;
  accent: string;
  onAccent: string;
  accentSoft: string;
  success: string;
  danger: string;
  dangerSoft: string;
  scrim: string;
  ripple: string;
}

export const lightPalette: Palette = {
  background: '#F8F7F2',
  surface: '#FFFFFF',
  sunken: '#ECEBE3',
  border: '#DFDED3',
  text: '#12201D',
  textMuted: '#566560',
  accent: '#0B5A4E',
  onAccent: '#FFFFFF',
  accentSoft: '#DDEFEA',
  success: '#1B7F4B',
  danger: '#C62F2F',
  dangerSoft: '#FCEBEA',
  scrim: 'rgba(12, 18, 16, 0.45)',
  ripple: 'rgba(18, 32, 29, 0.08)',
};

export const darkPalette: Palette = {
  background: '#0C1210',
  surface: '#151E1B',
  sunken: '#1E2A26',
  border: '#2A3833',
  text: '#F3F4EE',
  textMuted: '#9BABA5',
  accent: '#FFB733',
  onAccent: '#1F1500',
  accentSoft: '#33290F',
  success: '#6FD3A0',
  danger: '#FF9A93',
  dangerSoft: '#331A1C',
  scrim: 'rgba(0, 0, 0, 0.6)',
  ripple: 'rgba(243, 244, 238, 0.12)',
};
