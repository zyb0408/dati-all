<template>
  <div class="help-container">
    <div class="help-header">
      <h1>系统使用说明</h1>
      <p>欢迎使用答题系统！本指南将帮助您快速上手并充分利用系统的各项功能。</p>
    </div>

    <div class="help-content">
      <div class="toc">
        <h2>目录</h2>
        <ul>
          <li><a href="#change-password">修改密码</a></li>
          <li><a href="#create-subject">创建学科</a></li>
          <li><a href="#create-question">制作题目</a></li>
          <li><a href="#import-questions">导入题目</a></li>
          <li><a href="#batch-delete">批量删除题目</a></li>
          <li><a href="#reset-answered">重置答题状态</a></li>
        </ul>
      </div>

      <div class="help-section" id="change-password">
        <h2>修改密码</h2>
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <p>在页面右上角点击您的用户名，选择"个人信息"选项。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <p>在个人信息页面中找到"修改密码"区域。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-content">
            <p>输入当前密码和新密码，确认新密码后点击"保存"按钮。</p>
          </div>
        </div>
        <div class="note">
          <strong>提示：</strong>密码应至少包含6个字符，建议使用字母、数字和特殊字符的组合以增强安全性。
        </div>
      </div>

      <div class="help-section" id="create-subject">
        <h2>创建学科</h2>
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <p>在首页点击"学科练习"进入学科列表页面。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <p>点击"管理我的学科"按钮进入学科管理页面。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-content">
            <p>点击"添加学科"按钮，在弹出的表单中输入学科名称。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">4</div>
          <div class="step-content">
            <p>点击"保存"按钮完成学科创建。</p>
          </div>
        </div>
        <div class="note">
          <strong>注意：</strong>每个用户最多可以创建10个学科，学科名称在同一个用户下必须唯一。
        </div>
      </div>

      <div class="help-section" id="create-question">
        <h2>制作题目</h2>
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <p>在首页点击"学科练习"进入学科列表页面，然后点击"管理我的学科"。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <p>在学科管理页面点击"添加题目"按钮。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-content">
            <p>填写题目内容，选择学科、难度和题目类型。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">4</div>
          <div class="step-content">
            <p>根据题目类型填写选项和正确答案：</p>
            <ul>
              <li><strong>选择题：</strong>填写选项A-D的内容，并选择正确答案。</li>
              <li><strong>判断题：</strong>选择正确答案为"对"或"错"。</li>
            </ul>
          </div>
        </div>
        <div class="step">
          <div class="step-number">5</div>
          <div class="step-content">
            <p>可选：添加提示信息帮助答题者。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">6</div>
          <div class="step-content">
            <p>点击"保存"按钮完成题目创建。</p>
          </div>
        </div>
        <div class="note">
          <strong>提示：</strong>普通用户最多可以创建1000道题目。
        </div>
      </div>

      <div class="help-section" id="import-questions">
        <h2>导入题目</h2>
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <p>在学科管理页面点击"批量导入"按钮。</p>
          </div>
        </div>
        <div classdiv class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <p>选择准备好的CSV文件并点击"导入"按钮。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-content">
            <p>CSV文件格式要求：</p>
            <pre>题目内容,学科ID,难度(1-3),类型(1-2),选项A,选项B,选项C,选项D,正确答案,提示
这是第一道题的内容,1,1,1,选项A,选项B,选项C,选项D,A,这是提示信息
这是第二道题的内容,1,2,2,,,,"对",这是判断题的提示</pre>
          </div>
        </div>
        <div class="note">
          <strong>说明：</strong>
          <ul>
            <li>难度：1-简单，2-中等，3-困难</li>
            <li>类型：1-选择题，2-判断题</li>
            <li>选择题需要填写选项A-D，判断题不需要</li>
            <li>正确答案：选择题填A/B/C/D，判断题填"对"/"错"</li>
          </ul>
        </div>
      </div>

      <div class="help-section" id="batch-delete">
        <h2>批量删除题目</h2>
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <p>在学科管理页面的题目列表中，勾选需要删除的题目。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <p>点击"批量删除"按钮。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">3</div>
          <div class="step-content">
            <p>在确认对话框中点击"确定"完成删除操作。</p>
          </div>
        </div>
        <div class="note">
          <strong>警告：</strong>删除操作不可恢复，请谨慎操作。
        </div>
      </div>

      <div class="help-section" id="reset-answered">
        <h2>重置答题状态</h2>
        <div class="step">
          <div class="step-number">1</div>
          <div class="step-content">
            <p>在学科管理页面点击"重置已答题目"按钮。</p>
          </div>
        </div>
        <div class="step">
          <div class="step-number">2</div>
          <div class="step-content">
            <p>在确认对话框中点击"确定"将所有已答题目重置为未答状态。</p>
          </div>
        </div>
        <div class="note">
          <strong>用途：</strong>重置后可以重新练习已答过的题目。
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HelpView'
}
</script>

<style scoped>
.help-container {
  padding: 20px;
  max-width: 1000px;
  margin: 0 auto;
}

.help-header {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.help-header h1 {
  color: #42b983;
  margin-bottom: 10px;
}

.help-header p {
  font-size: 1.1em;
  color: #666;
  margin: 0;
}

.toc {
  background-color: #e8f4f1;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 30px;
}

.toc h2 {
  color: #42b983;
  margin-top: 0;
}

.toc ul {
  list-style-type: none;
  padding: 0;
}

.toc ul li {
  margin: 10px 0;
}

.toc ul li a {
  color: #42b983;
  text-decoration: none;
  font-weight: 500;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.toc ul li a:hover {
  background-color: #d4edda;
  text-decoration: underline;
}

.help-section {
  margin-bottom: 40px;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  background-color: white;
}

.help-section h2 {
  color: #42b983;
  border-bottom: 2px solid #42b983;
  padding-bottom: 10px;
  margin-top: 0;
}

.step {
  display: flex;
  margin-bottom: 20px;
}

.step-number {
  background-color: #42b983;
  color: white;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 15px;
  font-weight: bold;
}

.step-content {
  flex: 1;
}

.step-content p {
  margin: 0 0 10px 0;
  line-height: 1.6;
}

.step-content ul {
  margin: 10px 0;
  padding-left: 20px;
}

.step-content ul li {
  margin: 5px 0;
}

.step-content pre {
  background-color: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 0.9em;
  border: 1px solid #eee;
}

.note {
  background-color: #fff3cd;
  border-left: 4px solid #ffc107;
  padding: 15px;
  border-radius: 0 4px 4px 0;
  margin-top: 15px;
}

.note strong {
  color: #856404;
}

.note ul {
  margin: 10px 0;
  padding-left: 20px;
}

.note ul li {
  margin: 5px 0;
}
</style>