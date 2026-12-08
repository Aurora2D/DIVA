package com.ericahotts.diva;

import android.content.Context;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.webkit.WebView;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/* Botão "Imprimir / Salvar em PDF" no app de Android.
   Dentro do app, o window.print() do navegador não faz nada. Este plugin abre a tela de
   impressão do próprio Android com a página do app (já com o estilo de impressão),
   onde dá pra escolher uma impressora ou "Salvar como PDF".
   O JS chama Capacitor.nativePromise('Imprimir', 'imprimir', { titulo }) e a promessa só
   termina quando a tela de impressão fecha (pra fechar de volta as gavetas abertas). */
@CapacitorPlugin(name = "Imprimir")
public class ImprimirPlugin extends Plugin {

    @PluginMethod
    public void imprimir(PluginCall call) {
        final String titulo = call.getString("titulo", "DIVA");
        getActivity().runOnUiThread(() -> {
            try {
                WebView webView = getBridge().getWebView();
                PrintManager pm = (PrintManager) getActivity().getSystemService(Context.PRINT_SERVICE);
                if (pm == null) { call.reject("Impressão indisponível neste aparelho."); return; }
                final PrintDocumentAdapter base = webView.createPrintDocumentAdapter(titulo);
                PrintDocumentAdapter adapter = new PrintDocumentAdapter() {
                    @Override public void onStart() { base.onStart(); }
                    @Override public void onLayout(PrintAttributes velhos, PrintAttributes novos, CancellationSignal cancel, LayoutResultCallback cb, Bundle extras) {
                        base.onLayout(velhos, novos, cancel, cb, extras);
                    }
                    @Override public void onWrite(PageRange[] paginas, ParcelFileDescriptor destino, CancellationSignal cancel, WriteResultCallback cb) {
                        base.onWrite(paginas, destino, cancel, cb);
                    }
                    @Override public void onFinish() {
                        base.onFinish();
                        call.resolve();
                    }
                };
                pm.print(titulo, adapter, new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build());
            } catch (Exception e) {
                call.reject("Não consegui abrir a impressão.", e);
            }
        });
    }
}
