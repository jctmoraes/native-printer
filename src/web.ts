import { WebPlugin } from '@capacitor/core';

import type { NativePrinterPlugin } from './definitions';

export class NativePrinterWeb extends WebPlugin implements NativePrinterPlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }

  async print(options: { html: string }): Promise<void> {
    console.log('NativePrinter Web: Printing HTML', options.html.substring(0, 100) + '...');
    
    // No ambiente web, abre uma nova janela para impressão
    const printWindow = window.open('', '_blank', 'width=800,height=600');
    if (printWindow) {
      printWindow.document.write(options.html);
      printWindow.document.close();
      printWindow.focus();
      
      // Auto-print após carregamento
      setTimeout(() => {
        printWindow.print();
      }, 1000);
    } else {
      throw new Error('Não foi possível abrir janela de impressão');
    }
  }

  async isAvailable(): Promise<{ available: boolean }> {
    // No ambiente web, sempre retorna true se window.print estiver disponível
    return { available: typeof window !== 'undefined' && typeof window.print === 'function' };
  }
}
