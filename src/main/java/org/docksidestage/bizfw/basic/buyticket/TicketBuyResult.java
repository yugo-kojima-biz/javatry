package org.docksidestage.bizfw.basic.buyticket;

// done kojima javadoc, author追加お願いします by jflute (2026/11/24)
// ここは新しいクラスで概念もわかりにくいので、1行概要こめんとも入れておきましょう

// #1on1: Resultという言葉、入れ物クラス感が強い (役所の青いトレー) (2026/10/19)
// もしTicketCreatorとかだったら、中でTicketを発行(new)しても違和感がない。

/**
 * Represents the result of a ticket purchase, containing the issued ticket and change.<br>
 * (チケット購入の結果として、発行されたチケットと釣り銭を持ちます。)
 *
 * @author yugo-kojima-biz
 */
public final class TicketBuyResult {

    private final Ticket ticket;
    // done kojima このprice変数は使ってないので削除でOK (しかもpublic) by jflute (2026/11/24)
    private final int change;

    /**
     * Creates a result for a ticket purchase.
     *
     * @param ticket the ticket issued to the guest
     * @param change the amount of change retuned to the guest
     *
     * @throws NullPointerException if {@code ticket} is {@code null}
     */
    public TicketBuyResult(Ticket ticket, int change){
        if (ticket == null){
            throw new NullPointerException("ticket");
        }
        this.ticket = ticket;
        this.change = change;
    }

    // done kojima 括弧を統一 by jflute (2026/11/24)
    // #1on1: $JavaDoc必須チェックは？できるか？ (2026/12/09)
    // Mavenでもできるかもしれないけどちょっと知らない。
    // Editor(IDE)の機能で、チェックするようにできる。
    // publicメソッドだけ必須にするとかそういうのは時々ある。
    // ただ、重要なメソッドなのか？そうでもないメソッドなのか？
    // ここは自動で判別できないので、必須にするとそうでもないメソッドが面倒になりがち。
    /**
     * Returns the ticket issued in this purchase.
     *
     * @return the issued ticket.
     */
    public Ticket getTicket()
    {
        return ticket;
    }
    /**
     * Returns the amount of change in this purchase.
     *
     * @return the change amount
     */
    public int getChange()
    {
        return change;
    }
}
