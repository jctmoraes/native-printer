export interface NativePrinterPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
  print(options: { html: string }): Promise<void>;
  isAvailable(): Promise<{ available: boolean }>;
}
