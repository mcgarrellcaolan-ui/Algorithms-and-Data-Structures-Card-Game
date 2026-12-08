// One node in a linked chain: holds some data and a link to the next node
public class MyNode<T> {
    private T data;
    private MyNode<T> next;

    public MyNode(T data) {
        this.data = data;
        this.next = null;
    }

    public T getData() { return data; }
    public MyNode<T> getNext() { return next; }
    public void setNext(MyNode<T> next) { this.next = next; }
}