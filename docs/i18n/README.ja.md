# BayScope (`bay-scope`) - 日本語

OBD-II故障コードのデコード、スパークプラグ、ベルト、エンジンオイル漏れの点検を並行して実行できます。

## 概要
BayScopeは、DIYメカニックおよびプロの整備士向けに構築された高度なオフラインファーストの自動車診断コマンドデッキです。信頼性の高いオフラインのSAE J2012 P/B/C/U故障コードデコーダーと、フリーズフレームの妥当性計算、およびインタラクティブなエンジンルーム摩耗アトラスを組み合わせます。

## 主な機能
- **オフライン SAE J2012 デコーダー**: インターネット接続を必要とせず、深刻度のスコアリングと確率ランキング付きのP/B/C/U故障コード検索。
- **フリーズフレーム妥当性カリキュレーター**: STFT/LTFT燃料トリム、冷却水の暖機傾き、充電電圧を評価して、隠れたバキューム漏れやサーモスタットの故障を特定。
- **インタラクティブBayアトラス**: スパークプラグインシュレーターの堆積物、補機ベルトのリブ亀裂、および液漏れの識別に関する視覚的比較ガイド。
- **セッション記録とハンドオフ**: 診断セッションを記録し、クリーンなプレーンテキストまたはCSVのメカニックハンドオフノートを出力。
- **Pro Gemini 2.5 Flash トリアージ (Proティア)**: 故障コードとスパークプラグ・液体状態を相関させるマルチモーダルAIエンジンルーム写真分析。
- **マルチデバイスガレージ同期**: Firebase Auth (Googleサインイン) とCloud Firestoreによる安全な車両フリートのバックアップ。
- **ブランド入りメカニックブリーフ**: ライブOBDテレメトリーと注釈付きエンジンルーム点検写真を組み合わせた包括的なPDFレポートを生成。

## アーキテクチャと技術スタック
- **UI**: Jetpack Compose、Material 3、Barlow Condensed & JetBrains Monoタイポグラフィ、エッジツーエッジサポート。
- **アーキテクチャ**: クリーンMVVM、Kotlin Coroutines & Flow、Roomローカルデータベース、DataStoreプレフィレンス。
- **デュアルフレーバー**: `foss` (100%オープンソース、トラッカー/プロプライエタリバイナリなし) および `play` (Google Play Billing v8、Firebase Auth、Gemini AI)。

## プライバシーポリシー
[BayScope プライバシーポリシー](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bay-scope)

## ビルド手順
```bash
# FOSSデバッグAPKのビルド
./gradlew :app:assembleFossDebug

# ユニットテストおよび計装テストの実行
./gradlew :app:testFossDebugUnitTest
```

## ライセンス
Apache-2.0 © 2026 Northfield Software LTD.
