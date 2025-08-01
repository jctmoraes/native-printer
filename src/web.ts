import { WebPlugin } from '@capacitor/core';

import type { NativePrinterPlugin } from './definitions';

export class NativePrinterWeb extends WebPlugin implements NativePrinterPlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
}
