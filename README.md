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

## ver. 7.2 New Features (Release Number: 2)

No new features have been added.

## ver. 7.2 Improvements (Release Number: 2)

- Repository
  - #7219031 Add an option to control whether nodes are disabled when communication with agents times out in the DHCP support feature

- Calendar
  - #7219223 Improve display performance for calendars containing a large number of detailed settings with substitution enabled

- Maintenance
  - #7220381 Enhance hinemos_clear_tmp.sh/ps1 to display a list and count of data to be cleared

- Self-check
  - #7219973 Add SNMPv3 support for SNMP polling used by the Manager's self-check feature
  - #7222015 Improve the self-check feature to help users identify incorrect SNMP connection settings

- Account
  - #7222433 Restrict users who do not belong to the Administrators role from modifying the Administrators role and its member users

For details, refer to [release note](https://github.com/hinemos/hinemos/releases).

## Documentation

English manuals will be available soon.

## License

GNU General Public License (GPL)
