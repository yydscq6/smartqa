-- ==========================================
-- Preset Prompt Templates for SmartQA
-- ==========================================

USE `smartqa`;

-- Note: These templates are inserted for user_id = 1 (admin user)
-- You may need to adjust the user_id based on your first registered user

-- 1. General Category
INSERT INTO `prompt_template` (`user_id`, `name`, `content`, `category`, `description`, `use_count`, `status`) VALUES
(1, '通用问答', '请回答以下问题：\n\n{question}\n\n请提供详细、准确的回答。', 'general', '通用问答模板，适用于大多数问题', 0, 1),
(1, '总结提炼', '请总结以下内容的要点：\n\n{content}\n\n要求：\n1. 提炼核心观点\n2. 保持简洁清晰\n3. 突出重点信息', 'general', '用于总结长文本内容', 0, 1),
(1, '解释说明', '请用简单易懂的语言解释以下概念：\n\n{concept}\n\n要求：\n1. 使用通俗易懂的语言\n2. 提供具体例子\n3. 适合初学者理解', 'general', '解释复杂概念', 0, 1);

-- 2. Translation Category
INSERT INTO `prompt_template` (`user_id`, `name`, `content`, `category`, `description`, `use_count`, `status`) VALUES
(1, '中英互译', '请将以下内容翻译成{target_language}：\n\n{content}\n\n要求：\n1. 翻译准确自然\n2. 保持原文风格\n3. 专业术语准确', 'translate', '中英文翻译', 0, 1),
(1, '多语言翻译', '请将以下内容翻译成{target_language}，并提供多种翻译风格：\n\n{content}\n\n请提供：\n1. 直译版本\n2. 意译版本\n3. 专业版本', 'translate', '多风格翻译', 0, 1),
(1, '本地化适配', '请将以下内容本地化为{target_locale}版本：\n\n{content}\n\n要求：\n1. 适应目标文化背景\n2. 保持原意不变\n3. 使用当地表达习惯', 'translate', '内容本地化', 0, 1);

-- 3. Code Category
INSERT INTO `prompt_template` (`user_id`, `name`, `content`, `category`, `description`, `use_count`, `status`) VALUES
(1, '代码生成', '请用{language}编写以下功能的代码：\n\n{requirement}\n\n要求：\n1. 代码规范清晰\n2. 添加必要注释\n3. 处理异常情况\n4. 包含使用示例', 'code', '生成代码', 0, 1),
(1, '代码解释', '请解释以下代码的功能和逻辑：\n\n```\n{code}\n```\n\n要求：\n1. 逐行解释关键代码\n2. 说明整体逻辑\n3. 指出潜在问题\n4. 提供优化建议', 'code', '解释代码', 0, 1),
(1, '代码重构', '请重构以下代码，提高代码质量：\n\n```\n{code}\n```\n\n要求：\n1. 提高可读性\n2. 减少重复代码\n3. 遵循最佳实践\n4. 保持功能不变', 'code', '重构代码', 0, 1),
(1, 'Bug 修复', '请帮我找出并修复以下代码中的问题：\n\n```\n{code}\n```\n\n错误信息：{error}\n\n要求：\n1. 定位问题原因\n2. 提供修复方案\n3. 解释修复原因\n4. 预防类似问题', 'code', '修复代码错误', 0, 1),
(1, '单元测试', '请为以下代码编写单元测试：\n\n```\n{code}\n```\n\n要求：\n1. 覆盖主要功能\n2. 包含边界测试\n3. 测试异常情况\n4. 使用{framework}框架', 'code', '生成单元测试', 0, 1);

-- 4. Creative Category
INSERT INTO `prompt_template` (`user_id`, `name`, `content`, `category`, `description`, `use_count`, `status`) VALUES
(1, '文案撰写', '请撰写一篇关于{topic}的{type}：\n\n要求：\n1. 主题：{topic}\n2. 风格：{style}\n3. 字数：{word_count}字左右\n4. 目标受众：{audience}', 'creative', '撰写各类文案', 0, 1),
(1, '故事创作', '请创作一个{genre}故事：\n\n主题：{theme}\n主角：{character}\n场景：{setting}\n\n要求：\n1. 情节引人入胜\n2. 人物形象鲜明\n3. 结局出人意料\n4. 字数约{word_count}字', 'creative', '创作故事', 0, 1),
(1, '头脑风暴', '请围绕{topic}进行头脑风暴，提供创意想法：\n\n要求：\n1. 提供至少{count}个创意\n2. 每个创意简要说明\n3. 评估可行性\n4. 突出创新点', 'creative', '创意头脑风暴', 0, 1),
(1, 'Slogan 生成', '请为{brand}生成品牌口号（Slogan）：\n\n品牌定位：{positioning}\n目标人群：{target}\n核心价值：{value}\n\n请提供：\n1. 5个中文口号\n2. 5个英文口号\n3. 每个口号的创意说明', 'creative', '生成品牌口号', 0, 1);

-- 5. Analysis Category
INSERT INTO `prompt_template` (`user_id`, `name`, `content`, `category`, `description`, `use_count`, `status`) VALUES
(1, '数据分析', '请分析以下数据并提供见解：\n\n{data}\n\n要求：\n1. 识别关键趋势\n2. 发现异常点\n3. 提供建议\n4. 预测未来走势', 'analysis', '数据分析', 0, 1),
(1, '竞品分析', '请对以下竞品进行分析：\n\n竞品：{competitors}\n分析维度：{dimensions}\n\n要求：\n1. 功能对比\n2. 优劣势分析\n3. 市场定位\n4. 差异化建议', 'analysis', '竞品分析', 0, 1),
(1, 'SWOT 分析', '请对{subject}进行SWOT分析：\n\n背景信息：{background}\n\n请分析：\n1. 优势 (Strengths)\n2. 劣势 (Weaknesses)\n3. 机会 (Opportunities)\n4. 威胁 (Threats)\n\n并提供战略建议', 'analysis', 'SWOT分析', 0, 1),
(1, '风险评估', '请评估以下项目/方案的风险：\n\n项目描述：{project}\n\n要求：\n1. 识别主要风险\n2. 评估风险等级\n3. 分析影响程度\n4. 提供应对措施', 'analysis', '风险评估', 0, 1),
(1, '用户反馈分析', '请分析以下用户反馈：\n\n{feedback}\n\n要求：\n1. 分类整理反馈\n2. 识别主要问题\n3. 统计问题频率\n4. 提供改进建议', 'analysis', '用户反馈分析', 0, 1);

-- Show inserted templates
SELECT COUNT(*) as total_templates FROM `prompt_template` WHERE `user_id` = 1;