#!/bin/bash

# 整合測試運行腳本
# 運行所有整合測試並生成報告

echo "🚀 開始運行整合測試..."

cd backend

# 清理之前的測試結果
echo "🧹 清理之前的測試結果..."
mvn clean

# 運行整合測試
echo "🧪 運行整合測試..."
mvn test -Dtest="*IntegrationTest" -Dspring.profiles.active=test

# 檢查測試結果
if [ $? -eq 0 ]; then
    echo "✅ 整合測試全部通過！"
    
    # 生成測試報告
    echo "📊 生成測試報告..."
    mvn surefire-report:report
    
    # 生成覆蓋率報告
    echo "📈 生成覆蓋率報告..."
    mvn jacoco:report
    
    echo "📋 報告已生成："
    echo "   - 測試報告: target/site/surefire-report.html"
    echo "   - 覆蓋率報告: target/site/jacoco/index.html"
    
    # 在 macOS 上自動打開報告
    if [[ "$OSTYPE" == "darwin"* ]]; then
        echo "🌐 自動打開測試報告..."
        open target/site/surefire-report.html
        open target/site/jacoco/index.html
    fi
    
else
    echo "❌ 整合測試失敗！"
    echo "📋 查看詳細錯誤信息："
    echo "   - 控制台輸出（上方）"
    echo "   - 測試報告: target/surefire-reports/"
    exit 1
fi

echo "🎉 整合測試完成！"
