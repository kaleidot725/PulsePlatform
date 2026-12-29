---
layout: home

hero:
  name: PulsePlatform
  text: AI エージェントでデスクトップ・モバイルアプリを開発する
  tagline: Compose Multiplatform 向けの実行可能なアーキテクチャルールと Kotlin MVI ライブラリ。AI エージェントが生成するコードの構造を一定に保ちます。
  actions:
    - theme: brand
      text: PulsePlatform とは
      link: /ja/guide/
    - theme: alt
      text: デスクトップのクイックスタート
      link: /ja/guide/getting-started
    - theme: alt
      text: モバイルのクイックスタート
      link: /ja/guide/getting-started-mobile

features:
  - icon: 💡
    title: アイデアをそのままアプリに
    details: デスクトップ（JVM）、モバイル（Android・iOS）、またはその両方を 1 つのコードベースで開発できます。モジュール構成や UI の配置ルールが明確なため、設計の迷いを減らし機能開発に集中できます。
  - icon: 🤖
    title: AI エージェント向けの設計
    details: アーキテクチャ規約をユニットテストとして実行できます。ルール違反があれば対象ファイルと修正内容がエラーとして表示されるため、AI エージェントがコンパイルエラーと同じ感覚で自動修正できます。
  - icon: ✅
    title: テストとして実行できるルール
    details: UI 構成、State やメッセージの型、Repository、モジュール間依存、Koin 設定、文字列リソースの使用を Konsist テストで一括検証できます。
  - icon: 🧩
    title: 統一された画面構造
    details: 状態を持たない純粋な Section / Component と、ViewModel を接続する層を明確に分離します。ルールが求める構成をそのまま自然に書ける MVI ライブラリを提供します。
  - icon: 🪟
    title: デスクトップとモバイルを適切に分離
    details: デスクトップは PulseContainer で複数ペインを連携させ、モバイルは 1 画面 1 ViewModel でシンプルに保ちます。domain や data は共有しつつ、UI はプラットフォームごとに最適化できます。
  - icon: 🛠️
    title: Compose Multiplatform ベース
    details: JVM デスクトップ、Android、iOS のすべてを Kotlin と Compose で記述します。State・Action・Event による単方向データフローで状態を管理します。
---
