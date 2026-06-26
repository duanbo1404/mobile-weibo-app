# 协作流程

## 分支

- `main`：稳定版本和最终提交版本。
- `develop`：日常集成分支。
- `feature/xxx`：功能开发分支。
- `fix/xxx`：问题修复分支。

## 开发步骤

```powershell
git checkout develop
git pull origin develop
git checkout -b feature/功能名
```

完成后提交：

```powershell
git add .
git commit -m "feat: 完成功能说明"
git push -u origin feature/功能名
```

然后在 GitHub 创建 Pull Request，目标分支选择 `develop`。

## Issue 规范

每个功能、Bug、测试任务都先建 Issue，写清目标、负责人和验收标准。PR 描述中使用 `Closes #编号` 关联 Issue。

