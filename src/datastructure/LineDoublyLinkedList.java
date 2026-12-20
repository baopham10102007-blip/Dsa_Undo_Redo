package datastructure;

public class LineDoublyLinkedList {
    private LineNode head;     // Dong dau tien cua van ban
    private LineNode tail;     // Dong cuoi cung cua van ban
    private LineNode cursor;   // Con tro tro toi dong hien tai
    private int lineCount;     // Tong so dong hien co trong danh sach
    // Tra ve nut dau danh sach
    public LineNode getHead(){
        return head;
    }
    // Tuong tu tra ve nut cuoi
    public LineNode getTail() {
        return tail;
    }
    //nut hien tai ma con tro dang dung
    public LineNode getCursor() {
        return cursor;
    }

    // Cap nhat vi tri con tro toi mot nut cu the (dung khi Undo/Redo hoac nhay dong)
    public void setCursor(LineNode cursor) {
        this.cursor = cursor;
    }
    // Overload 2 tham so de tuong thich voi DeleteLineCommand, EditLineCommand, InsertLineCommand
    public void setCursor(LineNode cursor, int index) {
        this.cursor = cursor;
    }

    // Tra ve tong so dong
    public int size() {
        return lineCount;
    }
    // Kiem tra van ban co dang rong hay khong
    public boolean isEmpty() {
        return lineCount == 0 || head == null;
    }

    // Xoa sach toan bo dong va dua danh sach ve trang thai rong
    public void clear() {
        LineNode curr = head;
        while (curr != null) {
            LineNode next = curr.next;
            curr.prev = null;
            curr.next = null;
            curr = next;
        }
        head = null;
        tail = null;
        cursor = null;
        lineCount = 0;
    }

    // Them mot dong moi vao cuoi danh sach (dung khi doc file) va tra ve nut vua tao
    public LineNode appendLine(String text) {
        LineNode newNode = new LineNode(text);
        if (head == null) {
            head = tail = cursor = newNode;
        } else {
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
        }
        lineCount++;
        return newNode;
    }
    /*
    *Chen mot dong moi ngay sau vi tri con tro hien tai
    *va chuyen con tro sang dong moi tao
    */
    public LineNode insertAfterCursor(String text) {
        LineNode newNode = new LineNode(text);
        if (head == null) {
            //Th 1: Danh sach dang rong -> nut moi tro thanh head, tail va cursor
            head = tail = cursor = newNode;
        } else if (cursor == null) {
            // Neu cursor bi null khi danh sach khong rong -> chen vao dau danh sach
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
            cursor = newNode;
        } else if (cursor == tail) {
            // Th 2: Con tro dang o cuoi -> noi vao sau tail va cap nhat tail
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
            cursor = newNode;
        } else {
            // Th 3: Chen chen vao giua cursor va cursor.next
            newNode.prev = cursor;
            newNode.next = cursor.next;
            cursor.next.prev = newNode;
            cursor.next = newNode;
            cursor = newNode;
        }
        lineCount++;
        return newNode;
    }
    /*
    * Xoa mot nut khoi danh sach, xu ly day du 4 truong hop bien
    * va dam bao cursor khong bao gio tro vao nut da bi xoa
    * */
    public void removeNode(LineNode target) {
        if (target == null || head == null) {
            return;
        }
        // Neu cursor đứng đúng nut bi xoa, doi cursor sang nut ke tiep (hoac nut truoc do)
        if (cursor == target) {
            cursor = (target.next != null) ? target.next : target.prev;
        }

        if (head == tail && target == head) {
            // Bien 1: Danh sach chi co duy nhat 1 nut -> ve trang thai rong hoan toan
            head = tail = cursor = null;
        } else if (target == head) {
            // Bien 2: Xoa nut dau (head)
            head = head.next;
            if (head != null) {
                head.prev = null;
            }
        } else if (target == tail) {
            // Bien 3: Xoa nut cuoi (tail)
            tail = tail.prev;
            if (tail != null) {
                tail.next = null;
            }
        } else {
            // Bien 4: Xoa nut nam o giua -> noi truc tiep prev voi next
            if (target.prev != null) {
                target.prev.next = target.next;
            }
            if (target.next != null) {
                target.next.prev = target.prev;
            }
        }
        // Ngat lien ket cua nut bi xoa de tranh tham chieu treo
        target.prev = null;
        target.next = null;
        lineCount = Math.max(0, lineCount - 1);
    }
    //Chen lai mot nut co san vao dung giua prevNode va nextNode
    //Thuong dung khi Undo lenh xoa dong de khoi phuc dung vi tri cu
    public void insertBetween(LineNode prevNode, LineNode nextNode, LineNode node) {
        if (node == null) {
            return;
        }
        node.prev = prevNode;
        node.next = nextNode;

        if (prevNode != null) {
            prevNode.next = node;
        } else {
            head = node; // Khong co nut truoc -> nut nay la head moi
        }

        if (nextNode != null) {
            nextNode.prev = node;
        } else {
            tail = node; // Khong co nut sau -> nut nay la tail moi
        }

        if (head == null) {
            head = tail = node;
        }
        cursor = node;
        lineCount++;
    }
    // Di chuyen con tro len dong tren, tra ve false neu da o dong dau hoac rong
    public boolean moveUp() {
        if (cursor == null || cursor.prev == null) {
            return false;
        }
        cursor = cursor.prev;
        return true;
    }
    // Di chuyen con tro xuong dong duoi, tra ve false neu da o dong cuoi hoac rong
    public boolean moveDown() {
        if (cursor == null || cursor.next == null) {
            return false;
        }
        cursor = cursor.next;
        return true;
    }
    // Nhay con tro toi dong thu lineNumber (danh so tu 1..lineCount)
    public boolean goToLine(int lineNumber) {
        if (lineNumber < 1 || lineNumber > lineCount || isEmpty()) {
            return false;
        }
        LineNode target = getNodeAt(lineNumber);
        if (target == null) {
            return false;
        }
        cursor = target;
        return true;
    }
    /*
     * Lay nut tai vi tri dong lineNumber (1-based).
     * So sanh khoang cach tu cursor, head va tail de chon diem xuat phat it buoc duyet nhat.
     * */
    public LineNode getNodeAt(int lineNumber) {
        if (lineNumber < 1 || lineNumber > lineCount || isEmpty()) {
            return null;
        }
        int currentIndex = getCursorIndex();
        int distFromHead = lineNumber - 1;
        int distFromTail = lineCount - lineNumber;
        int distFromCursor = (cursor != null) ? Math.abs(lineNumber - currentIndex) : Integer.MAX_VALUE;

        if (distFromCursor <= distFromHead && distFromCursor <= distFromTail && cursor != null) {
            // Duyet truc tiep tu cursor hien tai
            LineNode curr = cursor;
            while (currentIndex < lineNumber && curr.next != null) {
                curr = curr.next;
                currentIndex++;
            }
            while (currentIndex > lineNumber && curr.prev != null) {
                curr = curr.prev;
                currentIndex--;
            }
            return curr;
        } else if (distFromHead <= distFromTail) {
            // Duyet xuoi tu head
            LineNode curr = head;
            for (int i = 1; i < lineNumber && curr != null; i++) {
                curr = curr.next;
            }
            return curr;
        } else {
            // Duyet nguoc tu tail
            LineNode curr = tail;
            for (int i = lineCount; i > lineNumber && curr != null; i--) {
                curr = curr.prev;
            }
            return curr;
        }
    }
    // Tra ve chi so dong (1-based) cua con tro hien tai; tra ve 0 neu danh sach rong
    public int getCursorIndex() {
        if (isEmpty() || cursor == null) {
            return 0;
        }
        int index = 1;
        LineNode curr = head;
        while (curr != null) {
            if (curr == cursor) {
                return index;
            }
            curr = curr.next;
            index++;
        }
        return 1;
    }
}