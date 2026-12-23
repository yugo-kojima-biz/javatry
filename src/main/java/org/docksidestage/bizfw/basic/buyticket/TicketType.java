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

import java.util.EnumMap;

// done jflute 次回1on1にて、enum自体の仕組みのお話をする予定 (2026/11/24)
// #1on1: enumって何を識別子にしているのか？どういう仕組なのか？ (2026/12/09)

// int sea = 7; // $7 → Good
// String land = "oneman"; // $アドレス → Good
// TicketType piari = TicketType.ONE_DAY; // $たしかに...
//  → 同じくアドレス、TicketTypeの(ONE_DAYの)インスタンスへのアドレス
// enumにもインスタンスはある。
//
// ちょこっと昔話:
// enumは2005年くらいから導入された。それまでenumなかった。
// どうしてたんだろう？
// $想像つかない、ID振るとか!?
// 良い発想、何かしら種別を識別できれば良いので、intのIDでもいいかもしれない。
/*
public class TradTicketType {
    public static final TradTicketType ONE_DAY = new TradTicketType();
    public static final TradTicketType TWO_DAY = new TradTicketType();
    ...
    
    private TradTicketType() { // ONE_DAYのインスタンスを絶対に一個にするため
    }
}

if (ticket.getTicketType() == TradTicketType.ONE_DAY) {
    // ↑enumと同じような使い方ができる
    // enumの列挙は、自分自身を種別分だけnewして保持しているようなもの

    // ↑Javaで "==" は、インスタンスの同一性を比較する (アドレスを比較する)
    // (同質性ではない同一性)
    // new String("mystic") と new String("mystic") は同質だけど同一ではない。
    // new String("mystic").equals(new String("mystic")) → true
    // new String("mystic") == new String("mystic") → false
    // コンストラクターをprivateにすることで、別インスタンス同士で比較されることがなくなる。
}
 */
// なので、enumは...
// 「インスタンス限定型クラス」とも言える。
// インスタンスの個数が固定化されている。
// なので、インスタンスそのものが識別子になる。存在そのものが識別子。
// (IDが要らない、あえて言うと、アドレスがIDになってる)
//
// enumは、特別だけど、そんなに特別じゃない。わりと普通のクラス。
// enum的使い方のクラスを文法でレールを敷いて作りやすくした。
// (少なくともJavaのenumの表現はそんな感じ)
//
// これが、今後の別のレビューにもつながってきます。

// 作業方針(小嶋)
// idea:enumに値を持たせる
// 書き始めて思ったこと：チケットの金額が直書きなのが気になる
// → 定数宣言を書き込む or ( db / tsv 管理 )？
// 前者は新たにファイルを作成する？→ ファイルがわざわざ増えるのもモヤモヤする
// 認知負荷と丁寧さはトレードオフ？ → 機能の大きさのせいなだけ？
// 後者はmap<なにか>みたいな感じで展開して値を使用する？
//
// イメージしやすい前者から実装
// → そもそもこの書き方がナンセンスな可能性も否めない
// TicketTypeがpriceを持たないのが読みづらい
// 別々に管理したいというモチベがあれば分かれているのはいいのかもしれない
// 値段は変わる水物だと思えばTicketTypeの名前そのものの意味合い(NIGHT_ONLY_TWO_DAY → 2日、夜限定、値段はわからない)から外れる値段を分けるのもまあ一理ある？
// 在庫然りプロパティが増えていくとしたらいいのかもしれないという結論で一旦落ち着きました

// #1on1: ↑確かに。よく考えられています (2026/12/23)
// 変更の可能性が全然違うので、そういう業務的なニュアンスに着目したのは素晴らしい。

// #1on1: ちょとpriceのジレンマの思考トレーニング (2026/12/23)
// priceは別クラスで定義するという考え方を尊重するとして、
// どうにかするやり方を探ってみる。思いついたやり方たち↓
//
// e.g. TicketTypeで別クラスの定数を利用して紐づけるやり方
//      (この場合、TicketTypeがpriceという存在を意識することになる)
//  ONE_DAY(1, TicketPrices.ONE_DAY_PRICE,false),
//
// e.g. Prices側でmapで紐づけるやり方 (switch caseをmapにしただけとも言える)
//      (この場合、TicketTypeはpriceという存在を意識せず、pricesで独立完結することになる)
/*
private static final EnumMap<TicketType,Integer> priceByTypeMap = new EnumMap<>(TicketType.class); // TicketTypeを"key"に空の在庫表？を作成する **"TicketType.class"** → クラスリテラル！！！
static {
    priceByTypeMap.put(TicketType.ONE_DAY, 7400);
    priceByTypeMap.put(TicketType.TWO_DAY, 13200);
}
*/

/**
 * Represents the types of park tickets available for purchase. <br>
 * (販売するパークチケットの種類を表します。)
 *
 * @author yugo-kojima-biz
 */
public enum TicketType {
//    ONE_DAY, TWO_DAY, FOUR_DAY, NIGHT_ONLY_TWO_DAY
    ONE_DAY(1,false),
    TWO_DAY(2,false),
    FOUR_DAY(4,false),
    NIGHT_ONLY_TWO_DAY(2,true);

    private final int availableCount;
    private final boolean nightOnly;

    /**
     * Creates a ticket type with the specified usage.
     *
     * @param availableCount the number of park visits allowed by ticket.
     * @param nightOnly {@code true} if the ticket can only be used at night
     */
    TicketType(int availableCount, boolean nightOnly) {
        this.availableCount = availableCount;
        this.nightOnly = nightOnly;
    }
    /**
     * Returns the number of park visits allowed by ticket.
     *
     * @return the number of park visits allowed by ticket.
     */
    public int getAvailableCount() { return availableCount; };
    /**
     * Returns whether the ticket can only be used at the night.
     *
     * @return {@code true} if the ticket can only be used at night
     */
    public boolean isNightOnly() { return nightOnly; }
}
