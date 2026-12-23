/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */

package org.docksidestage.bizfw.basic.buyticket;

/**
 * Represents the prices associated with each park ticket type.
 *
 * @author yugo-kojima-biz
 */
public final class TicketPrices {
    
    /**
     * Returns the price for a specified ticket type.
     *
     * @param type the type of park ticket
     * @return the price for a specified ticket type.
     * @throws NullPointerException if {@code type} is {@code null}
     * @throws IllegalArgumentException if no price is defined for {@code type}
     */
    public int getPrice(TicketType type) {
        switch(type) {
//        return switch (type) {
//            case ONE_DAY -> 7400; // っていう書き方がjava14以降だとできる？これだと1行に収まって綺麗, java8だとreturn switchが使えない？ IDEの自動補完で強制的に2行にされる
            case ONE_DAY: return 7400;
            case TWO_DAY: return 13200;
            case FOUR_DAY: return 22400;
            case NIGHT_ONLY_TWO_DAY: return 7400;

            default: throw new IllegalArgumentException("Unknown ticket type:" + type);
        }
    }
}
