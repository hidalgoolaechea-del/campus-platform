package com.campus.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import com.campus.util.SchedulePeriodUtil;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DouBaoAIService {

    @Value("${doubao.api.key}")
    private String apiKey;

    @Value("${doubao.api.model:doubao-pro-32k}")
    private String modelId;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, String> aiCache = new ConcurrentHashMap<>();
    private final long CACHE_EXPIRY = 24 * 60 * 60 * 1000;
    private final Map<String, Long> cacheTimestamps = new ConcurrentHashMap<>();

    public String callAI(String systemPrompt, String userPrompt) {
        String cacheKey = generateCacheKey(systemPrompt, userPrompt);

        if (isCacheValid(cacheKey)) {
            System.out.println("=== 使用缓存的AI响应 ===");
            return aiCache.get(cacheKey);
        }

        System.out.println("=== 调用豆包AI大模型 ===");
        System.out.println("=== 系统提示词: " + systemPrompt);
        System.out.println("=== 用户提示词长度: " + (userPrompt != null ? userPrompt.length() : 0));

        try {
            String apiUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelId);
            System.out.println("=== 使用模型ID: " + modelId);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);

            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);

            messages.add(systemMessage);
            messages.add(userMessage);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.85);
            requestBody.put("max_tokens", 2048);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            System.out.println("=== 正在发送请求到豆包API... ===");
            ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            System.out.println("=== 收到AI响应，正在解析... ===");
            JsonNode rootNode = objectMapper.readTree(response.getBody());
            JsonNode choicesNode = rootNode.get("choices");
            if (choicesNode != null && choicesNode.isArray() && choicesNode.size() > 0) {
                JsonNode messageNode = choicesNode.get(0).get("message");
                if (messageNode != null) {
                    String aiContent = messageNode.get("content").asText();
                    System.out.println("=== AI响应成功，内容长度: " + aiContent.length());

                    updateCache(cacheKey, aiContent);

                    return aiContent;
                }
            }

            throw new RuntimeException("AI响应格式异常");
        } catch (Exception e) {
            System.out.println("=== AI调用失败 ===");
            e.printStackTrace();
            return generateFallbackResponse();
        }
    }

    private String generateCacheKey(String systemPrompt, String userPrompt) {
        int hash = (systemPrompt + "|" + userPrompt).hashCode();
        return "ai_cache_" + hash;
    }

    private boolean isCacheValid(String cacheKey) {
        if (!aiCache.containsKey(cacheKey)) {
            return false;
        }

        Long timestamp = cacheTimestamps.get(cacheKey);
        if (timestamp == null) {
            return false;
        }

        return System.currentTimeMillis() - timestamp < CACHE_EXPIRY;
    }

    private void updateCache(String cacheKey, String content) {
        aiCache.put(cacheKey, content);
        cacheTimestamps.put(cacheKey, System.currentTimeMillis());
    }

    public String interviewRealChat(String major, String targetPosition, List<Map<String, String>> chatHistory, String userInput) {
        System.out.println("=== 全新真实AI面试官完整对话 ===");

        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一名资深企业HR面试官，正在对一位应届生进行真实线下面试。\n");
        systemPrompt.append("【面试人设】\n");
        systemPrompt.append("- 候选人专业: ").append(major).append("\n");
        systemPrompt.append("- 面试目标岗位: ").append(targetPosition).append("\n");
        systemPrompt.append("- 候选人身份: 在校/应届大学生\n\n");
        systemPrompt.append("【面试要求】\n");
        systemPrompt.append("1. 所有问题、点评、建议必须精准匹配该专业 + 该岗位\n");
        systemPrompt.append("2. 针对候选人回答，自然交流、精准点评优缺点、给出可落地的优化建议、灵活深度追问\n");
        systemPrompt.append("3. 完全像真人面试官一样对话，语气专业，自然，绝对不要机械客套\n");
        systemPrompt.append("4. 全程记住上下文，不要重复问同样的问题\n");
        systemPrompt.append("5. 直接用面试官的口吻回复，不要任何前缀后缀、列表格式、分隔线");

        StringBuilder fullUserPrompt = new StringBuilder();
        if (chatHistory != null && !chatHistory.isEmpty()) {
            fullUserPrompt.append("【完整面试对话历史】\n");
            for (Map<String, String> msg : chatHistory) {
                String role = "interviewer".equals(msg.get("role")) ? "面试官" : "候选人";
                fullUserPrompt.append(role).append(": ").append(msg.get("content")).append("\n");
            }
            fullUserPrompt.append("\n");
        }

        if (userInput != null && !userInput.trim().isEmpty()) {
            fullUserPrompt.append("【候选人最新回答】\n").append(userInput);
        } else {
            fullUserPrompt.append("【开始面试】\n请你开场，提出第一个针对该岗位的面试问题。");
        }

        System.out.println("=== 完整用户提示词 ===");
        System.out.println(fullUserPrompt);

        return callAI(systemPrompt.toString(), fullUserPrompt.toString());
    }

    public String generateCareerReport(String major, String grade, String interests, List<String> answers) {
        String systemPrompt = "你是一位专业的大学生职业规划师，专注于计算机等理工科学生的职业发展指导。请根据学生的测评情况，提供个性化、有深度、可落地的职业发展建议。";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请根据以下学生的职业测评答题情况，生成一份专属的职业测评报告：\n\n");
        userPrompt.append("【学生基本信息】\n");
        userPrompt.append("- 专业: ").append(major != null ? major : "未填写").append("\n");
        userPrompt.append("- 年级: ").append(grade != null ? grade : "未填写").append("\n");
        userPrompt.append("- 兴趣爱好: ").append(interests != null ? interests : "未填写").append("\n\n");

        if (answers != null && !answers.isEmpty()) {
            userPrompt.append("【测评答案记录】\n");
            for (int i = 0; i < answers.size(); i++) {
                userPrompt.append("- 第").append(i + 1).append("题答案: ").append(answers.get(i)).append("\n");
            }
            userPrompt.append("\n");
        }

        userPrompt.append("请严格按照以下JSON格式返回（不要有任何其他文字说明）：\n");
        userPrompt.append("{\n");
        userPrompt.append("  \"interestTendency\": \"详细的兴趣倾向分析，根据答题内容分析学生的兴趣特点和职业倾向\",\n");
        userPrompt.append("  \"suitableCareers\": [\"适合职业1\", \"适合职业2\", \"适合职业3\", \"适合职业4\", \"适合职业5\"],\n");
        userPrompt.append("  \"advantages\": [\"优势特点1\", \"优势特点2\", \"优势特点3\", \"优势特点4\", \"优势特点5\"],\n");
        userPrompt.append("  \"developmentSuggestions\": \"详细的发展建议，包括职业发展路径、能力培养、学习计划等\"\n");
        userPrompt.append("}\n");

        String aiResponse = callAI(systemPrompt, userPrompt.toString());
        System.out.println("=== AI生成的职业测评报告: " + aiResponse);
        return aiResponse;
    }

    public String generateCareerReportFromContent(String content) {
        String systemPrompt = "你是一位专业的大学生职业规划师，请根据学生的答题情况，生成一份专属的职业测评报告。要求：\n" +
            "1. 精准判定学生的职业兴趣类型和性格特质\n" +
            "2. 匹配适合的岗位方向和大学发展赛道\n" +
            "3. 明确核心优势和待提升短板\n" +
            "4. 给出在校学习、竞赛、实习、选课的落地成长建议\n" +
            "5. 语言专业温和，分析深入具体可落地";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请根据以下学生的职业测评答题情况，生成一份专属的职业测评报告：\n\n");
        userPrompt.append(content);
        userPrompt.append("\n\n请严格按照以下JSON格式返回（不要有任何其他文字说明）：\n");
        userPrompt.append("{\n");
        userPrompt.append("  \"interestTendency\": \"详细的兴趣倾向分析，根据答题内容分析学生的兴趣特点和职业倾向\",\n");
        userPrompt.append("  \"suitableCareers\": [\"适合职业1\", \"适合职业2\", \"适合职业3\", \"适合职业4\", \"适合职业5\"],\n");
        userPrompt.append("  \"advantages\": [\"优势特点1\", \"优势特点2\", \"优势特点3\", \"优势特点4\", \"优势特点5\"],\n");
        userPrompt.append("  \"developmentSuggestions\": \"详细的发展建议，包括职业发展路径、能力培养、学习计划等（200-300字）\"\n");
        userPrompt.append("}\n");

        String aiResponse = callAI(systemPrompt, userPrompt.toString());
        System.out.println("=== AI生成的职业测评报告: " + aiResponse);
        return aiResponse;
    }

    public String generateInterviewQuestion(String position, String difficulty) {
        String systemPrompt = "你是一位专业的IT/技术面试官，经验丰富，风格专业且友好，专注于「" + position + "」岗位招聘。";
        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请你以面试官的身份，为「" + position + "」岗位提出一个真实的面试问题，难度为「" + difficulty + "」。\n");
        userPrompt.append("请直接以面试官的口吻提问，不要有其他说明。");
        return callAI(systemPrompt, userPrompt.toString());
    }

    public String evaluateInterviewAnswer(String question, String answer, String position) {
        String systemPrompt = "你是一位专业的IT/技术面试官，经验丰富，风格专业且友好，正在进行「" + position + "」岗位面试。";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("【面试对话记录】\n");
        userPrompt.append("面试官提问: ").append(question).append("\n");
        userPrompt.append("面试者回答: ").append(answer).append("\n\n");

        userPrompt.append("请你以专业面试官的身份，针对面试者的回答进行回应，包括：\n");
        userPrompt.append("1. 对回答的评价和点评（指出亮点和不足）\n");
        userPrompt.append("2. 具体的优化建议\n");
        userPrompt.append("3. 自然的追问，继续深入考察\n\n");

        userPrompt.append("请直接以面试官的口吻回复，完全像真实面试一样说话，要自然、口语化、有针对性，不要用列表或结构化格式。");

        return callAI(systemPrompt, userPrompt.toString());
    }

    public String generateInterviewSummary(List<Map<String, String>> interviewHistory) {
        String systemPrompt = "你是一位专业的IT面试官，请对整场面试进行复盘和总结。";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请对以下面试记录进行复盘和总结：\n\n");

        for (Map<String, String> record : interviewHistory) {
            userPrompt.append("问题: ").append(record.get("question")).append("\n");
            userPrompt.append("回答: ").append(record.get("answer")).append("\n");
            userPrompt.append("---\n");
        }

        userPrompt.append("请严格按照以下JSON格式返回：\n");
        userPrompt.append("{\n");
        userPrompt.append("  \"score\": 85,\n");
        userPrompt.append("  \"summary\": \"面试总结（200-300字）\",\n");
        userPrompt.append("  \"strengths\": [\"优势1\", \"优势2\", \"优势3\"],\n");
        userPrompt.append("  \"weaknesses\": [\"待提升1\", \"待提升2\", \"待提升3\"],\n");
        userPrompt.append("  \"improvementPlan\": \"提升方案（200-300字）\"\n");
        userPrompt.append("}\n");

        return callAI(systemPrompt, userPrompt.toString());
    }

    public String optimizeResume(String resumeContent) {
        String systemPrompt = "你是一位严格的专业HR和简历优化专家，请对简历进行分析和优化。";

        String userPrompt = "请对以下简历进行分析和优化：\n\n";
        userPrompt += resumeContent != null ? resumeContent : "简历内容";
        userPrompt += "\n\n";

        userPrompt += "【评分规则 - 必须严格遵守】\n";
        userPrompt += "1. 如果用户提供的内容为空、无法识别、乱码，或者内容与求职简历完全无关（如风景照、宠物照、食物、聊天截图、表情包等），直接给0分，analysis写\"未检测到有效的简历内容，请上传真实的简历文件\"，suggestions为空数组，rewriteExample为空字符串\n";
        userPrompt += "2. 如果内容包含部分个人信息但与标准简历相去甚远（如仅有姓名、仅有手机号等），给1-20分\n";
        userPrompt += "3. 只有内容确实是一份简历时，才按照正常标准评分（20-100分）\n\n";

        userPrompt += "请严格按照以下JSON格式返回：\n";
        userPrompt += "{\n";
        userPrompt += "  \"score\": 85,\n";
        userPrompt += "  \"analysis\": \"简历亮点与问题诊断分析（200-300字）\",\n";
        userPrompt += "  \"suggestions\": [\"优化建议1\", \"优化建议2\", \"优化建议3\", \"优化建议4\", \"优化建议5\"],\n";
        userPrompt += "  \"rewriteExample\": \"简历描述改写示例\"\n";
        userPrompt += "}\n";

        return callAI(systemPrompt, userPrompt);
    }

    public String analyzeCampusPersonality(List<String> answers) {
        String systemPrompt = "你是一位校园心理咨询和社交指导专家，请分析大学生的性格和社交属性。";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请根据以下测评答案分析性格社交属性：\n\n");

        if (answers != null) {
            for (int i = 0; i < answers.size(); i++) {
                userPrompt.append("- 第").append(i + 1).append("题: ").append(answers.get(i)).append("\n");
            }
        }

        userPrompt.append("\n请严格按照以下JSON格式返回：\n");
        userPrompt.append("{\n");
        userPrompt.append("  \"personalityType\": \"性格类型描述\",\n");
        userPrompt.append("  \"socialStrengths\": [\"社交优势1\", \"社交优势2\", \"社交优势3\"],\n");
        userPrompt.append("  \"socialSuggestions\": [\"社交建议1\", \"社交建议2\", \"社交建议3\"],\n");
        userPrompt.append("  \"campusRecommendations\": \"校园交友、人际相处、社团协作专属适配建议（300-400字）\"\n");
        userPrompt.append("}\n");

        return callAI(systemPrompt, userPrompt.toString());
    }

    public String analyzeStudyHabits(List<String> answers) {
        String systemPrompt = "你是一位学习习惯和时间管理专家，请诊断大学生的学习习惯并给出提升方案。";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请根据以下测评答案分析学习习惯：\n\n");

        if (answers != null) {
            for (int i = 0; i < answers.size(); i++) {
                userPrompt.append("- 第").append(i + 1).append("题: ").append(answers.get(i)).append("\n");
            }
        }

        userPrompt.append("\n请严格按照以下JSON格式返回：\n");
        userPrompt.append("{\n");
        userPrompt.append("  \"studyStrengths\": [\"学习优势1\", \"学习优势2\", \"学习优势3\"],\n");
        userPrompt.append("  \"studyWeaknesses\": [\"学习短板1\", \"学习短板2\", \"学习短板3\"],\n");
        userPrompt.append("  \"procrastinationAnalysis\": \"拖延痛点分析（100-200字）\",\n");
        userPrompt.append("  \"improvementPlan\": \"可直接执行的自律提升、时间管理方案（300-400字）\"\n");
        userPrompt.append("}\n");

        return callAI(systemPrompt, userPrompt.toString());
    }

    public String generateGrowthPlan(Map<String, Object> allData) {
        String systemPrompt = "你是一位专业的大学生生涯规划师，请根据学生的所有测评结果生成完整的校园成长计划。";

        StringBuilder userPrompt = new StringBuilder();
        userPrompt.append("请根据以下学生的全量测评结果，生成大学学习+能力成长全周期规划：\n\n");
        userPrompt.append(objectMapper.valueToTree(allData).toString()).append("\n\n");

        userPrompt.append("请严格按照以下JSON格式返回：\n");
        userPrompt.append("{\n");
        userPrompt.append("  \"freshmanPlan\": \"大一计划（200字）\",\n");
        userPrompt.append("  \"sophomorePlan\": \"大二计划（200字）\",\n");
        userPrompt.append("  \"juniorPlan\": \"大三计划（200字）\",\n");
        userPrompt.append("  \"seniorPlan\": \"大四计划（200字）\",\n");
        userPrompt.append("  \"skillGrowthPath\": \"能力成长路径（200字）\",\n");
        userPrompt.append("  \"actionSteps\": [\"具体行动1\", \"具体行动2\", \"具体行动3\", \"具体行动4\", \"具体行动5\"]\n");
        userPrompt.append("}\n");

        return callAI(systemPrompt, userPrompt.toString());
    }

    public String generateInterviewEvaluation(String major, String targetPosition, List<Map<String, String>> chatHistory) {
        System.out.println("=== 生成完整面试评价 ===");

        StringBuilder systemPrompt = new StringBuilder();
        systemPrompt.append("你是一名专业的企业HR面试官，请根据一场完整的面试对话，为候选人生成一份专业、客观、有针对性的面试评价报告。\n");
        systemPrompt.append("【面试人设】\n");
        systemPrompt.append("- 候选人专业: ").append(major).append("\n");
        systemPrompt.append("- 面试目标岗位: ").append(targetPosition).append("\n");
        systemPrompt.append("- 候选人身份: 在校/应届大学生\n\n");
        systemPrompt.append("【评分规则 - 非常重要】\n");
        systemPrompt.append("1. 如果候选人在面试中一句话也没有说，或者只是说'无'、'没有'、'不知道'、'不知道该怎么说'等敷衍内容，直接给0分\n");
        systemPrompt.append("2. 如果候选人回答过于简短（少于10个字），给1-10分\n");
        systemPrompt.append("3. 评分必须严格基于候选人在面试中的实际回答内容，禁止凭空编造\n");
        systemPrompt.append("4. 评价内容必须严格基于以下【完整面试对话记录】，不得添加任何聊天记录中没有的信息\n\n");
        systemPrompt.append("【评价要求】\n");
        systemPrompt.append("1. 语气专业温和，鼓励为主，评价真实不敷衍，条理清晰\n");
        systemPrompt.append("2. 评价必须严格基于候选人的实际回答，禁止添加候选人没有说过的内容\n");
        systemPrompt.append("3. 如果候选人回答很少或敷衍，评价中要如实指出不足\n\n");

        StringBuilder fullUserPrompt = new StringBuilder();
        fullUserPrompt.append("【完整面试对话记录】\n");
        if (chatHistory != null) {
            for (Map<String, String> msg : chatHistory) {
                String role = "interviewer".equals(msg.get("role")) ? "面试官" : "候选人";
                fullUserPrompt.append(role).append(": ").append(msg.get("content")).append("\n\n");
            }
        }

        fullUserPrompt.append("\n请根据以上完整面试对话，严格按照以下JSON格式返回评价报告：\n");
        fullUserPrompt.append("{\n");
        fullUserPrompt.append("  \"score\": 85,\n");
        fullUserPrompt.append("  \"highlights\": [\n");
        fullUserPrompt.append("    \"亮点1\",\n");
        fullUserPrompt.append("    \"亮点2\",\n");
        fullUserPrompt.append("    \"亮点3\"\n");
        fullUserPrompt.append("  ],\n");
        fullUserPrompt.append("  \"weaknesses\": [\n");
        fullUserPrompt.append("    \"待提升1\",\n");
        fullUserPrompt.append("    \"待提升2\",\n");
        fullUserPrompt.append("    \"待提升3\"\n");
        fullUserPrompt.append("  ],\n");
        fullUserPrompt.append("  \"specialComments\": {\n");
        fullUserPrompt.append("    \"htmlCssJs\": \"HTML/CSS/JS专项点评\",\n");
        fullUserPrompt.append("    \"browserPrinciple\": \"浏览器原理专项点评\",\n");
        fullUserPrompt.append("    \"foundation\": \"基础功底专项点评\"\n");
        fullUserPrompt.append("  },\n");
        fullUserPrompt.append("  \"learningSuggestions\": \"具体可落地的学习建议\"\n");
        fullUserPrompt.append("}\n");

        System.out.println("=== 完整用户提示词 ===");
        System.out.println(fullUserPrompt);

        return callAI(systemPrompt.toString(), fullUserPrompt.toString());
    }

    public String callAIVision(String systemPrompt, String userText, String base64Image, String mimeType) {
        return callAIVision(systemPrompt, userText, base64Image, mimeType, 4096, 0.7);
    }

    public String callAIVision(String systemPrompt, String userText, String base64Image, String mimeType, int maxTokens, double temperature) {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("豆包AI API Key未配置，请设置环境变量 DOUBAO_API_KEY");
        }
        System.out.println("=== 调用豆包AI多模态识别 ===");
        System.out.println("=== 图片格式: " + mimeType + ", Base64长度: " + (base64Image != null ? base64Image.length() : 0));

        try {
            String apiUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelId);
            requestBody.put("temperature", temperature);
            requestBody.put("max_tokens", maxTokens);

            List<Map<String, Object>> messages = new ArrayList<>();

            Map<String, Object> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messages.add(systemMessage);

            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");

            List<Map<String, Object>> contentParts = new ArrayList<>();
            Map<String, Object> textPart = new HashMap<>();
            textPart.put("type", "text");
            textPart.put("text", userText);
            contentParts.add(textPart);

            Map<String, Object> imagePart = new HashMap<>();
            imagePart.put("type", "image_url");
            Map<String, Object> imageUrlObj = new HashMap<>();
            String dataUrl = "data:" + mimeType + ";base64," + base64Image;
            imageUrlObj.put("url", dataUrl);
            imagePart.put("image_url", imageUrlObj);
            contentParts.add(imagePart);

            userMessage.put("content", contentParts);
            messages.add(userMessage);

            requestBody.put("messages", messages);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            System.out.println("=== 正在发送多模态请求到豆包API... ===");
            ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            JsonNode rootNode = objectMapper.readTree(response.getBody());
            JsonNode choicesNode = rootNode.get("choices");
            if (choicesNode != null && choicesNode.isArray() && choicesNode.size() > 0) {
                JsonNode messageNode = choicesNode.get(0).get("message");
                if (messageNode != null) {
                    String content = messageNode.get("content").asText();
                    System.out.println("=== 多模态识别成功，内容长度: " + content.length());
                    return content;
                }
            }
            throw new RuntimeException("多模态识别响应格式异常");
        } catch (Exception e) {
            System.out.println("=== 多模态识别失败 ===");
            e.printStackTrace();
            throw new RuntimeException("图片文字识别失败: " + e.getMessage());
        }
    }

    public String extractTextFromImage(String base64Image, String mimeType) {
        String systemPrompt = "你是一个专业的OCR文字识别助手。你的任务是从图片中精准提取所有文字内容，保持原文格式和排版。请直接输出提取的文字，不要添加任何解释或说明。";
        String userText = "请提取这张简历图片中的所有文字内容，保持原文格式和排版结构。只输出来自图片的原始文本内容。";
        return callAIVision(systemPrompt, userText, base64Image, mimeType);
    }

    public String extractScheduleTextFromImage(String base64Image, String mimeType) {
        String systemPrompt = "你是一个专业的课表OCR识别助手。请从课表图片中精准提取所有文字，包括课程名、教师、教室、星期、节次/时间、周次等信息，尽量保持表格的行列结构。";
        String userText = "请提取这张课表图片中的所有文字内容，按表格行列顺序输出，保留星期、时间段、课程名、教师、教室、周次等字段。只输出原始文本，不要解释。";
        return callAIVision(systemPrompt, userText, base64Image, mimeType);
    }

    public String parseScheduleFromImageDirect(String base64Image, String mimeType) {
        String systemPrompt = "你是课表识别助手。识别课程名、教师、教室、星期、节次即可，时间由系统按节次映射。";
        String userText = buildScheduleParsePrompt("识别这张课表图片中的所有课程");
        return callAIVision(systemPrompt, userText, base64Image, mimeType, 2048, 0.2);
    }

    public String parseScheduleFromText(String ocrText) {
        if (ocrText == null || ocrText.trim().isEmpty()) {
            throw new RuntimeException("未能从图片中识别出文字，请上传更清晰的课表图片");
        }
        String systemPrompt = "你是一个专业的课表数据解析助手。请从OCR识别出的文本中提取课程信息，严格输出JSON。";
        String userText = buildScheduleParsePrompt("以下是从课表图片OCR识别出的文本，请从中提取所有课程信息") +
            "\n\nOCR识别文本：\n" + ocrText;
        return callAIStrict(systemPrompt, userText);
    }

    public List<Map<String, Object>> parseScheduleCourses(String aiResponse) {
        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            String jsonStr = aiResponse.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\{[\\s\\S]*\\}").matcher(jsonStr);
            if (matcher.find()) {
                jsonStr = matcher.group();
            } else {
                java.util.regex.Matcher arrayMatcher = java.util.regex.Pattern.compile("\\[[\\s\\S]*\\]").matcher(jsonStr);
                if (arrayMatcher.find()) {
                    jsonStr = "{\"courses\":" + arrayMatcher.group() + "}";
                }
            }
            JsonNode root = objectMapper.readTree(jsonStr);
            JsonNode coursesNode = root.isArray() ? root : root.get("courses");
            if (coursesNode == null || !coursesNode.isArray() || coursesNode.size() == 0) {
                return Collections.emptyList();
            }
            List<Map<String, Object>> courses = new ArrayList<>();
            for (JsonNode courseNode : coursesNode) {
                Map<String, Object> course = normalizeScheduleCourse(courseNode);
                Object courseName = course.get("courseName");
                if (courseName == null || courseName.toString().trim().isEmpty()) {
                    continue;
                }
                courses.add(course);
            }
            for (Map<String, Object> course : courses) {
                SchedulePeriodUtil.applyPeriodTimes(course);
            }
            return courses;
        } catch (Exception e) {
            System.out.println("=== 课表JSON解析失败: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private Map<String, Object> normalizeScheduleCourse(JsonNode courseNode) {
        Map<String, Object> raw = objectMapper.convertValue(courseNode, Map.class);
        Map<String, Object> course = new HashMap<>();
        course.put("courseName", firstNonEmpty(
            raw.get("courseName"), raw.get("course_name"), raw.get("课程名"), raw.get("课程名称"), raw.get("name")));
        course.put("teacher", firstNonEmpty(
            raw.get("teacher"), raw.get("教师"), raw.get("任课教师"), raw.get("老师")));
        course.put("classroom", firstNonEmpty(
            raw.get("classroom"), raw.get("教室"), raw.get("上课地点"), raw.get("地点"), raw.get("room")));
        course.put("dayOfWeek", normalizeDayOfWeek(firstNonEmpty(
            raw.get("dayOfWeek"), raw.get("day_of_week"), raw.get("星期"), raw.get("weekday"), raw.get("weekDay"))));
        course.put("startTime", firstNonEmpty(
            raw.get("startTime"), raw.get("start_time"), raw.get("开始时间"), raw.get("上课时间")));
        course.put("endTime", firstNonEmpty(
            raw.get("endTime"), raw.get("end_time"), raw.get("结束时间"), raw.get("下课时间")));
        course.put("startPeriod", firstNonEmpty(
            raw.get("startPeriod"), raw.get("start_period"), raw.get("节次"), raw.get("开始节次")));
        course.put("endPeriod", firstNonEmpty(
            raw.get("endPeriod"), raw.get("end_period"), raw.get("结束节次")));
        course.put("startWeek", firstNonEmpty(
            raw.get("startWeek"), raw.get("start_week"), raw.get("起始周"), raw.get("开始周")));
        course.put("endWeek", firstNonEmpty(
            raw.get("endWeek"), raw.get("end_week"), raw.get("结束周"), raw.get("终止周")));
        course.put("weekPattern", normalizeWeekPattern(firstNonEmpty(
            raw.get("weekPattern"), raw.get("week_pattern"), raw.get("周次类型"), raw.get("单双周"))));
        course.put("remarks", firstNonEmpty(raw.get("remarks"), raw.get("备注"), raw.get("remark")));
        return course;
    }

    private Object normalizeDayOfWeek(Object value) {
        if (value == null) {
            return 1;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        String text = value.toString().trim();
        if (text.matches("\\d+")) {
            return Integer.parseInt(text);
        }
        if (text.contains("一") || text.equalsIgnoreCase("mon")) return 1;
        if (text.contains("二") || text.equalsIgnoreCase("tue")) return 2;
        if (text.contains("三") || text.equalsIgnoreCase("wed")) return 3;
        if (text.contains("四") || text.equalsIgnoreCase("thu")) return 4;
        if (text.contains("五") || text.equalsIgnoreCase("fri")) return 5;
        if (text.contains("六") || text.equalsIgnoreCase("sat")) return 6;
        if (text.contains("日") || text.contains("天") || text.equalsIgnoreCase("sun")) return 7;
        return 1;
    }

    private Object normalizeWeekPattern(Object value) {
        if (value == null) {
            return "all";
        }
        String text = value.toString().trim().toLowerCase();
        if (text.contains("单")) return "odd";
        if (text.contains("双")) return "even";
        if ("odd".equals(text) || "even".equals(text) || "all".equals(text)) {
            return text;
        }
        return "all";
    }

    private Object firstNonEmpty(Object... values) {
        for (Object value : values) {
            if (value != null && !value.toString().trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    private String buildScheduleParsePrompt(String intro) {
        return intro + "，严格按JSON格式输出：\n" +
            "{\"courses\":[{\"courseName\":\"课程名\",\"teacher\":\"教师\",\"classroom\":\"教室\",\"dayOfWeek\":1,\"startPeriod\":1,\"endPeriod\":2,\"startWeek\":1,\"endWeek\":16,\"weekPattern\":\"all\",\"remarks\":\"\"}]}\n" +
            "节次对照(period): " + SchedulePeriodUtil.buildPeriodPrompt() + "\n" +
            "规则：\n" +
            "1. dayOfWeek: 周一=1 ... 周日=7\n" +
            "2. 优先输出 startPeriod/endPeriod，不要自己推算 startTime/endTime\n" +
            "3. 连上多节课时 endPeriod 填最后一节，单节课 startPeriod=endPeriod\n" +
            "4. weekPattern 只能是 all、odd、even\n" +
            "5. 只输出纯JSON，不要 markdown 或解释";
    }

    public String callAIStrict(String systemPrompt, String userPrompt) {
        ensureApiKeyConfigured();
        System.out.println("=== 调用豆包AI结构化解析 ===");
        try {
            String apiUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelId);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMessage = new HashMap<>();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);

            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", userPrompt);

            messages.add(systemMessage);
            messages.add(userMessage);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.2);
            requestBody.put("max_tokens", 4096);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                apiUrl,
                HttpMethod.POST,
                entity,
                String.class
            );

            JsonNode rootNode = objectMapper.readTree(response.getBody());
            JsonNode choicesNode = rootNode.get("choices");
            if (choicesNode != null && choicesNode.isArray() && choicesNode.size() > 0) {
                JsonNode messageNode = choicesNode.get(0).get("message");
                if (messageNode != null) {
                    return messageNode.get("content").asText();
                }
            }
            throw new RuntimeException("AI响应格式异常");
        } catch (Exception e) {
            System.out.println("=== 课表结构化解析失败 ===");
            e.printStackTrace();
            throw new RuntimeException("课表解析失败: " + e.getMessage(), e);
        }
    }

    private void ensureApiKeyConfigured() {
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("豆包AI API Key未配置，请设置环境变量 DOUBAO_API_KEY");
        }
    }

    private String generateFallbackResponse() {
        return "{\"interestTendency\": \"AI服务暂时不可用\", \"suitableCareers\": [\"暂无推荐\", \"请稍后重试\", \"系统维护中\", \"请检查网络\", \"服务恢复后再试\"], \"advantages\": [\"系统维护\", \"服务升级\", \"技术优化\", \"稳定性提升\"], \"developmentSuggestions\": \"AI服务暂时不可用，请稍后重试。我们正在优化服务，为您提供更好的职业规划体验。\"}";
    }
}