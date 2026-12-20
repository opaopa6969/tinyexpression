# Javaは「書ける」と「実行できる」を分けます

フェンス付きJavaブロックはJavaとして色分けされます。一方、Javaは式DSLの権限を越えて任意コードを実行できるため、DAPのコンパイル・実行は既定で無効です。

`allowJavaCodeBlocks: true` は、入力作者を信頼でき、プロセスやコンテナが十分に隔離されている場合だけ使用します。公開のTinyExpression Editorでは無効のままです。

playground から Java を実行するには、ユーザー設定 `tinyExpressionP4Lsp.playground.allowJavaCodeBlocks` を有効にします。既定は無効で、workspace の設定からは有効にできません。コードブロックを含む式は「Java で実行」を押したときだけ動きます。
