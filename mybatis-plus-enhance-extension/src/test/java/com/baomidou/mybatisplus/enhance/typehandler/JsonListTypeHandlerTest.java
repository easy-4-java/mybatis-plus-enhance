package com.baomidou.mybatisplus.enhance.typehandler;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonListTypeHandlerTest {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class Price {
        private int amount;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class Region {
        private String city;
    }

    static final class Rates {
        public List<Price> prices;
        public List<Region> regions;
    }

    @Test
    void readsEachFieldUsingItsOwnElementType() throws Exception {
        JsonListTypeHandler prices = new JsonListTypeHandler(List.class, Rates.class.getDeclaredField("prices"));
        JsonListTypeHandler regions = new JsonListTypeHandler(List.class, Rates.class.getDeclaredField("regions"));
        JsonListTypeHandler writer = new JsonListTypeHandler(List.class);
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:rates");
             PreparedStatement statement = connection.prepareStatement("select cast(? as varchar) as prices, cast(? as varchar) as regions")) {
            writer.setNonNullParameter(statement, 1, Collections.singletonList(new Price(12)), JdbcType.VARCHAR);
            writer.setNonNullParameter(statement, 2, Collections.singletonList(new Region("HZ")), JdbcType.VARCHAR);
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertEquals(Collections.singletonList(new Price(12)), prices.getNullableResult(result, "prices"));
                assertEquals(Collections.singletonList(new Region("HZ")), regions.getNullableResult(result, 2));
            }
        }
        assertThrows(RuntimeException.class, () -> prices.parse("["));
    }

    @Test
    @SuppressWarnings("unchecked")
    void writesSqlNullAndReturnsIndependentEditableEmptyLists() throws Exception {
        JsonListTypeHandler handler = new JsonListTypeHandler(List.class, Rates.class.getDeclaredField("prices"));
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:nullable_rates");
             PreparedStatement statement = connection.prepareStatement("select cast(? as varchar) as prices, '  ', 'null'")) {
            handler.setNonNullParameter(statement, 1, Collections.emptyList(), JdbcType.VARCHAR);
            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                assertNull(result.getString(1));
                List<Price> empty = (List<Price>) handler.getNullableResult(result, "prices");
                empty.add(new Price(5));
                assertEquals(Collections.singletonList(new Price(5)), empty);
                assertEquals(Collections.emptyList(), handler.getNullableResult(result, 2));
                assertEquals(Collections.emptyList(), handler.getNullableResult(result, 3));
            }
            try (CallableStatement call = connection.prepareCall("{? = call cast(null as varchar)}")) {
                call.registerOutParameter(1, Types.VARCHAR);
                call.execute();
                assertEquals(Collections.emptyList(), handler.getNullableResult(call, 1));
            }
        }
    }
}
