package datastructure;

public class LineNode {
    public String content;
    public LineNode prev;
    public LineNode next;
//Khoi tao mot dong moi; chuan hoa null thanh chuoi rong de tranh loi khi xu ly chuoi
    public LineNode(String content) {
        this.content = content == null ? "" : content;
    }
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = (content == null) ? "" : content;
    }

    public LineNode getPrev() {
        return prev;
    }

    public LineNode getNext() {
        return next;
    }
}