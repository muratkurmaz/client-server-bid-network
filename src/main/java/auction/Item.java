package auction;

/**
 * Represents one auction item and its current highest bid.
 */
public class Item {
    private String itemName;
    private double topQuoteAmount;
    private String clientIP;
    Item next;

    public Item(String itemName) {
        this.itemName = itemName;
        this.topQuoteAmount = 0.0;
        this.clientIP = "";
    }

    public String getItem() {
        return itemName;
    }

    public double getQuoteAmount() {
        return topQuoteAmount;
    }

    public void setQuoteAmount(double quoteAmount) {
        this.topQuoteAmount = quoteAmount;
    }

    public String getClientIP() {
        return clientIP;
    }

    public void setClientIP(String clientIP) {
        this.clientIP = clientIP;
    }
}
