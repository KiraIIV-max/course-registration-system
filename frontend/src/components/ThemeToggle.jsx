import { Moon, Sun } from 'lucide-react';
import { useTheme } from '../context/ThemeContext';

export default function ThemeToggle() {
  const { isDark, toggleTheme } = useTheme();

  return (
    <button className="theme-toggle" onClick={toggleTheme} aria-label="Toggle theme" title={isDark ? 'Switch to light mode' : 'Switch to dark mode'}>
      <span className={`toggle-pill ${!isDark ? 'active' : ''}`}><Sun size={16} /></span>
      <span className={`toggle-pill ${isDark ? 'active' : ''}`}><Moon size={16} /></span>
    </button>
  );
}
