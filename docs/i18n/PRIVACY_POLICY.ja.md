# BayScope プライバシーポリシー

**発効日:** 2026年12月  
**開発者:** Northfield Software LTD (Maani Singh)  
**住所:** 89 Queens Head Road, Birmingham, United Kingdom  
**連絡先:** maanindersinghsidhu@gmail.com  
**パッケージID:** `com.northfield.bayscope`

## 1. オフラインファーストの設計とローカルデータストレージ
BayScopeはデフォルトでオフラインで動作します。SAE J2012故障コードのデコード、フリーズフレーム妥当性の計算、およびエンジンルームの視覚的摩耗アトラスは、診断エントリをサーバーに送信することなく、デバイス上で完全に実行されます。車両プロファイル、診断セッション、および視覚的ベイ点検は、Android RoomとJetpack DataStoreを使用してデバイス上のローカルに保存されます。

## 2. オプションのAIベイ写真トリアージ (Proティア)
エンジンルームの画像を明示的に撮影または選択し、[AIベイ・トリアージを実行]をタップすると、選択した写真、入力されたOBD-IIコード、フリーズフレームのサマリー、およびオプションの観察メモがTLS経由でFirebase AI Logic (`gemini-2.5-flash`) に送信され、診断点検の推奨事項が生成されます。カメラとフォトピッカーの権限は、カメラまたはギャラリーをタップしたときにのみ要求され、画像が販売されたり、広告のためにBayScopeで使用されることはありません。

## 3. オプションのマルチデバイスガレージ同期 (Proティア)
Googleでのサインイン (Android Credential Manager経由) およびCloud Firestoreガレージ同期の有効化は完全に任意です。テナント `bay-scope-22qfd` にサインインしてクラウド同期をトリガーすることを選択した場合、メールアドレス、ユーザーUID、車両プロファイル、および保存された診断セッションは、認証されたアカウントパスの下にあるテナント分離されたCloud Firestoreデータベース (`bay-scope`) に保存され、複数のデバイス間でガレージログにアクセスできるようになります。いつでもサインアウトして、BayScopeをオフラインで使い続けることができます。

## 4. Google Play Billing とサブスクリプション
Proのサブスクリプションおよびライフタイムアップグレード (`bayscope_pro_monthly`, `bayscope_pro_yearly`, `bayscope_pro_lifetime`) は、Google Play Billingによって排他的に処理されます。Northfield Software LTDがお客様の支払いカードや銀行口座の詳細を収集または保存することはありません。

## 5. エクスポート、バックアップ、およびデータの削除
プレーンテキストのメカニックノート、CSVログ、メカニックハンドオフPDFブリーフ、およびJSONガレージバックアップは、エクスポートを開始したときにのみデバイス上で作成されます。保存されたセッション、点検、またはローカルアプリデータは、アプリ内またはAndroidのシステム設定からいつでも削除できます。また、クラウド同期されたFirestoreレコードの削除を求める場合は、maanindersinghsidhu@gmail.comまでメールでお問い合わせください。

## 6. お子様のプライバシーとポリシーの更新
BayScopeは、13歳未満のお子様を対象としていない自動車ワークショップツールです。このポリシーの更新は `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope` に掲載されます。
