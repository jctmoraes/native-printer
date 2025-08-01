export interface NativePrinterPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
}
