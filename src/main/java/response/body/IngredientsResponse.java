package response.body;

import java.util.List;

public class IngredientsResponse {
    private boolean success;
    private List<Data> data;

    public IngredientsResponse(boolean success, List<Data> data) {
        this.success = success;
        this.data = data;
    }

    public IngredientsResponse() {
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public List<Data> getData() {
        return data;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }
}
