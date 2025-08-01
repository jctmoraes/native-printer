import { registerPlugin } from '@capacitor/core';

import type { NativePrinterPlugin } from './definitions';

const NativePrinter = registerPlugin<NativePrinterPlugin>('NativePrinter', {
  web: () => import('./web').then((m) => new m.NativePrinterWeb()),
});

export * from './definitions';
export { NativePrinter };
