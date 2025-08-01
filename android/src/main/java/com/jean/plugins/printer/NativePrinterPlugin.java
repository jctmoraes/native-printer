package com.jean.plugins.printer;

import android.app.Activity;
import android.content.Context;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.JSObject;

@CapacitorPlugin(name = "NativePrinter")
public class NativePrinterPlugin extends Plugin {

    private static final String TAG = "NativePrinter";

    @PluginMethod
    public void echo(PluginCall call) {
        String value = call.getString("value");
        Log.d(TAG, "Echo called with value: " + value);
        JSObject ret = new JSObject();
        ret.put("value", value);
        call.resolve(ret);
    }

    @PluginMethod
    public void print(PluginCall call) {
        Log.d(TAG, "Print method called");
        
        String html = call.getString("html");
        if (html == null || html.isEmpty()) {
            Log.e(TAG, "HTML não fornecido");
            call.reject("HTML não fornecido.");
            return;
        }

        Activity activity = getActivity();
        if (activity == null) {
            Log.e(TAG, "Activity não disponível");
            call.reject("Activity não disponível.");
            return;
        }

        // Executar no thread principal
        Handler mainHandler = new Handler(Looper.getMainLooper());
        mainHandler.post(() -> {
            try {
                Log.d(TAG, "Criando WebView no thread principal");
                
                // Criar WebView no contexto da activity
                WebView webView = new WebView(activity);
                
                // Configurações básicas da WebView
                webView.getSettings().setJavaScriptEnabled(true);
                webView.getSettings().setLoadWithOverviewMode(true);
                webView.getSettings().setUseWideViewPort(true);
                
                Log.d(TAG, "WebView configurada, definindo WebViewClient");
                
                webView.setWebViewClient(new WebViewClient() {
                    @Override
                    public void onPageFinished(WebView view, String url) {
                        Log.d(TAG, "Página carregada, iniciando impressão");
                        
                        // Aguardar um pouco para garantir que a página foi totalmente renderizada
                        mainHandler.postDelayed(() -> {
                            try {
                                PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
                                if (printManager == null) {
                                    Log.e(TAG, "PrintManager não disponível");
                                    call.reject("Serviço de impressão não disponível.");
                                    return;
                                }
                                
                                Log.d(TAG, "Criando PrintDocumentAdapter");
                                PrintDocumentAdapter printAdapter = webView.createPrintDocumentAdapter("Documento_" + System.currentTimeMillis());
                                
                                // Configurações de impressão
                                PrintAttributes.Builder builder = new PrintAttributes.Builder();
                                builder.setMediaSize(PrintAttributes.MediaSize.ISO_A4);
                                builder.setResolution(new PrintAttributes.Resolution("default", "default", 300, 300));
                                builder.setMinMargins(PrintAttributes.Margins.NO_MARGINS);
                                
                                Log.d(TAG, "Iniciando job de impressão");
                                printManager.print("PrintJob_" + System.currentTimeMillis(), printAdapter, builder.build());
                                
                                Log.d(TAG, "Impressão iniciada com sucesso");
                                call.resolve();
                                
                            } catch (Exception e) {
                                Log.e(TAG, "Erro ao criar job de impressão", e);
                                call.reject("Erro ao criar job de impressão: " + e.getMessage());
                            }
                        }, 1000); // Aguarda 1 segundo após o carregamento
                    }
                    
                    @Override
                    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                        Log.e(TAG, "Erro ao carregar HTML: " + description + " (código: " + errorCode + ")");
                        call.reject("Erro ao carregar HTML: " + description);
                    }
                });

                Log.d(TAG, "Carregando HTML na WebView");
                // Carregar o HTML na WebView
                webView.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null);
                
            } catch (Exception e) {
                Log.e(TAG, "Erro ao inicializar impressão", e);
                call.reject("Erro ao inicializar impressão: " + e.getMessage());
            }
        });
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        Log.d(TAG, "isAvailable method called");
        
        try {
            Activity activity = getActivity();
            if (activity == null) {
                Log.w(TAG, "Activity não disponível para verificar disponibilidade");
                JSObject ret = new JSObject();
                ret.put("available", false);
                call.resolve(ret);
                return;
            }

            PrintManager printManager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
            boolean available = printManager != null;
            
            Log.d(TAG, "Serviço de impressão disponível: " + available);
            
            JSObject ret = new JSObject();
            ret.put("available", available);
            call.resolve(ret);
            
        } catch (Exception e) {
            Log.e(TAG, "Erro ao verificar disponibilidade", e);
            JSObject ret = new JSObject();
            ret.put("available", false);
            call.resolve(ret);
        }
    }
}
