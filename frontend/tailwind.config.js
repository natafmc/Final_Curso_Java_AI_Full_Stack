/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './src/**/*.{html,ts}',
    './index.html',
  ],
  safelist: [
    'bg-slate-800', 'bg-slate-100', 'bg-white', 'bg-emerald-50', 'bg-emerald-600', 'bg-emerald-700', 'bg-emerald-50\/50',
    'text-slate-100', 'text-slate-800', 'text-slate-500', 'text-slate-700', 'text-slate-600', 'text-slate-400',
    'text-emerald-600', 'text-emerald-700', 'text-emerald-800', 'text-red-700', 'text-amber-700', 'text-white',
    'border-slate-200', 'border-slate-300', 'border-emerald-500', 'border-emerald-200', 'border-red-200', 'border-amber-200', 'border-slate-100',
    'ring-1', 'ring-inset', 'ring-emerald-200', 'ring-red-200', 'ring-slate-200',
    'rounded-lg', 'rounded-full', 'rounded-xl',
    'shadow-sm', 'transition',
    'sticky', 'top-0', 'z-10',
    'backdrop-blur', 'outline-none',
    'cursor-pointer', 'disabled:opacity-50', 'focus:ring-2',
    'list-inside', 'list-disc', 'divide-y', 'divide-slate-100',
    'hover:bg-slate-100', 'hover:bg-emerald-700', 'hover:bg-slate-300', 'hover:bg-emerald-50', 'hover:bg-red-50',
    'focus:border-emerald-500', 'focus:ring-emerald-200',
    'disabled:cursor-not-allowed',
    'has-\[:checked\]:border-emerald-500', 'has-\[:checked\]:bg-emerald-50',
  ],
  theme: {
    extend: {},
  },
  plugins: [],
};
