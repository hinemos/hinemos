## Hinemos

<p align="center">
	<img alt="download" src="https://img.shields.io/github/downloads/hinemos/hinemos/total.svg"/>
	<img alt="license" src="https://img.shields.io/badge/license-GPL-blue.svg"/>
	<a href=https://twitter.com/Hinemos_INFO>
		<img alt="twitter" src="https://img.shields.io/twitter/follow/Hinemos_INFO.svg?style=social&label=Follow&maxAge=2592000"/>
	</a>
</p>

![Hinemos-logo](http://www.hinemos.info/files/images/HinemosLogo.png)

Hinemos is an integrated operations management software that maximizes the cost advantages of open source software to achieve "operational automation" such as "monitoring" and "jobs" for increasingly complex large-scale IT systems.

[README(Japanese version)](README.jp.md)  | [Hinemos Portal](http://www.hinemos.info/en/top) | [Package Downloads](https://github.com/hinemos/hinemos/releases/tag/v7.2.0_2#packages)

## Installation and Upgrade

The Hinemos Manager can be installed or upgraded using the following commands.

- For installing the Manager
  - RHEL 8.x  
```$ rpm -ivh https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el8.x86_64.rpm```
  - RHEL 9.x  
```$ rpm -ivh https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el9.x86_64.rpm```
  - RHEL 10.x  
```$ rpm -ivh https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el10.x86_64.rpm```

- For upgrading the Manager
  Upgrade the existing Hinemos Manager to Release Number 2 of the same version.

  - RHEL 8.x  
```$ rpm -Uvh --prefix=[Hinemos Manager installation directory] https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el8.x86_64.rpm```
  - RHEL 9.x  
```$ rpm -Uvh --prefix=[Hinemos Manager installation directory] https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el9.x86_64.rpm```
  - RHEL 10.x  
```$ rpm -Uvh --prefix=[Hinemos Manager installation directory] https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/hinemos-7.2-manager-7.2.0-2.el10.x86_64.rpm```

See the install document for details.

## Release Notes

See the [release notes](https://github.com/hinemos/hinemos/releases) for changes in each version. Each security release includes the source code for the fix and the build instructions.

## Documentation

English manuals will be available soon.

[Hinemos Basic Features Manual (Japanese, PDF)](https://github.com/hinemos/hinemos/releases/download/v7.2.0_2/ja_Base_Linux_7.2_rev7.pdf)

## License

GNU General Public License (GPL)
