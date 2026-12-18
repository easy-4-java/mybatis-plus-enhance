/*
 * Copyright (c) 2024-2026 ddd4j project. All rights reserved.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.baomidou.mybatisplus.enhance.typehandler;

import com.baomidou.mybatisplus.extension.handlers.Jackson3TypeHandler;

import java.lang.reflect.Field;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 为历史业务表保留空列表与 SQL NULL 的互转约定。用在启用 autoResultMap 的 List 字段上，
 * 元素类型和 JSON 编解码交给 MyBatis-Plus。需要区分 [] 和 NULL 的字段直接用 Jackson3TypeHandler。
 */
public final class JsonListTypeHandler extends Jackson3TypeHandler {

    /**
     * 创建写入参数处理器。
     * @param type 写入参数类型
     */
    public JsonListTypeHandler(Class<?> type) {
        super(type);
    }

    /**
     * 按字段的泛型声明恢复列表元素。
     * @param type 字段类型
     * @param field 含元素泛型声明的持久化字段
     */
    public JsonListTypeHandler(Class<?> type, Field field) {
        super(type, field);
    }

    @Override
    public String toJson(Object value) {
        return value instanceof List<?> && ((List<?>) value).isEmpty() ? null : super.toJson(value);
    }

    @Override
    public Object getNullableResult(ResultSet rs, String column) throws SQLException {
        Object result = super.getNullableResult(rs, column);
        return Objects.isNull(result) ? new ArrayList<>() : result;
    }

    @Override
    public Object getNullableResult(ResultSet rs, int index) throws SQLException {
        Object result = super.getNullableResult(rs, index);
        return Objects.isNull(result) ? new ArrayList<>() : result;
    }

    @Override
    public Object getNullableResult(CallableStatement statement, int index) throws SQLException {
        Object result = super.getNullableResult(statement, index);
        return Objects.isNull(result) ? new ArrayList<>() : result;
    }
}
