/* Imprimir / Salvar em PDF no app de Android.
   Dentro do app, window.print() não faz nada. Aqui ele passa a abrir a tela de impressão do
   Android (plugin "Imprimir" em android/.../ImprimirPlugin.java), onde dá pra salvar em PDF.
   No navegador nada muda. Os avisos beforeprint/afterprint são disparados na mão
   (a carta do mapa usa eles pra abrir e fechar as gavetas). */
(function(){
  function nativo(){try{return !!(window.Capacitor&&window.Capacitor.isNativePlatform&&window.Capacitor.isNativePlatform());}catch(e){return false;}}
  if(!nativo())return;
  var imprimindo=false;
  window.print=function(){
    if(imprimindo)return;
    imprimindo=true;
    try{window.dispatchEvent(new Event('beforeprint'));}catch(e){}
    var fim=function(){imprimindo=false;try{window.dispatchEvent(new Event('afterprint'));}catch(e){}};
    // espera um instante pra página se ajeitar (gavetas abertas) antes de fotografar pra impressão
    setTimeout(function(){
      window.Capacitor.nativePromise('Imprimir','imprimir',{titulo:'DIVA'}).then(fim,function(){
        fim();
        if(typeof avisar==='function')avisar('Não consegui abrir a impressão neste aparelho.');
      });
    },300);
  };
})();
