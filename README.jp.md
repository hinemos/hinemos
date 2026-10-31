## Hinemos

<p align="center">
	<img alt="download" src="https://img.shields.io/github/downloads/hinemos/hinemos/total.svg"/>
	<img alt="license" src="https://img.shields.io/badge/license-GPL-blue.svg"/>
	<a href=https://twitter.com/Hinemos_INFO>
		<img alt="twitter" src="https://img.shields.io/twitter/follow/Hinemos_INFO.svg?style=social&label=Follow&maxAge=2592000"/>
	</a>
</p>

![Hinemos-logo](http://www.hinemos.info/files/images/HinemosLogo.png)

Hinemosは大規模、複雑化するITシステムの「監視」や「ジョブ」といった「運用業務の自動化」を実現し、オープンソースソフトウェアが持つコストメリットを最大限に活用できる統合運用管理ソフトウェアです。

[README(English)](README.md) | [Hinemosポータル](http://www.hinemos.info/) | [パッケージダウンロード](https://github.com/hinemos/hinemos/releases/tag/v7.2.0_2#packages)

## インストール・バージョンアップ

Hinemosマネージャのインストールおよびバージョンアップは、以下のコマンドで実施できます。

- マネージャのインストール
  - RHEL 8.x  
```$ rpm -ivh https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el8.x86_64.rpm```
  - RHEL 9.x  
```$ rpm -ivh https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el9.x86_64.rpm```
  - RHEL 10.x  
```$ rpm -ivh https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el10.x86_64.rpm```

- マネージャのバージョンアップ
  既存のHinemosマネージャを同一バージョンのパッケージ（リリース番号：2）へ更新します。

  - RHEL 8.x  
```$ rpm -Uvh --prefix=[Hinemosマネージャのインストールディレクトリ] https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el8.x86_64.rpm```
  - RHEL 9.x  
```$ rpm -Uvh --prefix=[Hinemosマネージャのインストールディレクトリ] https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el9.x86_64.rpm```
  - RHEL 10.x  
```$ rpm -Uvh --prefix=[Hinemosマネージャのインストールディレクトリ] https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el10.x86_64.rpm```

詳細は[Hinemos ver.7.2 基本機能マニュアル](https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/ja_Base_Linux_7.2_rev7.pdf)をご覧下さい。


## ver.7.2新機能（リリース番号：2）

新機能の追加はございません。

## ver.7.2機能改善（リリース番号：2）

- リポジトリ
  - #7219031 DHCPサポート機能において、エージェントとの疎通タイムアウト時にノードを無効化するかを制御可能にする

- カレンダ
  - #7219223 振り替えが有効な詳細設定を多数含むカレンダ利用時の表示性能改善

- メンテナンス
  - #7220381 hinemos_clear_tmp.sh/ps1にて、クリアの対象となるデータの内容一覧や数を表示できるようにする

- セルフチェック
  - #7219973 マネージャのセルフチェック機能で使用するSNMPポーリングについて、SNMPv3に対応する
  - #7222015 セルフチェック機能に関わるSNMPでの接続設定不備についてユーザが気付けるようにする

- アカウント
  - #7222433 Administratorsロールに所属しないユーザによる、Administratorsロールおよび所属ユーザへの変更操作を制限する

詳細は[リリースノート](https://github.com/hinemos/hinemos/releases)をご覧下さい。

## ドキュメント

- Hinemos ver.7.2 基本機能マニュアル ([ja_Base_Linux_7.2_rev7.pdf](https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/ja_Base_Linux_7.2_rev7.pdf) )

## ライセンス

GNU General Public License (GPL)
