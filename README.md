# myron-kernel

Redmi K90 Pro Max（`myron`）自编译 GKI 内核。

## 目标

以**原厂可复现的要素**为基线，产出一个 Pandora 风格的内核：

| 要素 | 来源 |
|---|---|
| 代码基线 | AOSP ACK `android16-6.12`（与原厂同源） |
| 工具链 | Android Clang `r536225`（与原厂同版本） |
| 设备配置 | `myron_GKI.config`（社区验证的 myron vendor fragment） |
| 布局/AVB | 原厂 `boot.img` 作模板重打包 |

## 集成

- **KernelSU**：SukiSU-Nova，内置（builtin），非 LKM
- **SUSFS**：`simonpunk/susfs4ksu` 的 `gki-android16-6.12` 分支补丁

## 产物

- `Image.gz` —— 压缩后的内核镜像
- `kernel.config` —— 实际生效配置，用于核对

## 后续

`Image.gz` 需要以原厂 `boot.img` 为模板重打包为整分区镜像后才能刷入。
重打包保持 header v4、kernel 偏移、AVB 结构不变。

## 已知风险

设备为混版系统：system 侧 Android 17（`17OS4.0.261112.160620958.QCPECN.S`），
vendor/odm 仍为 Android 16（`OS4.0.7.1.XPMCN`）。
厂商模块按 `abogki561813157` 构建，与本次产物的兼容性未经实机验证。
