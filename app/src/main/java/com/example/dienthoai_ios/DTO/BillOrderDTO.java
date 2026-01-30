package com.example.dienthoai_ios.DTO;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class BillOrderDTO {

    @SerializedName("_id")
    String _id;

    @SerializedName("listbilldetais")
    List<BillDetailDTO> listbilldetais;   // <== dùng BillDetailDTO mới

    String status;
    int totalPayment;
    String timestart;
    String timeend;
    // getter + setter
    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }

    public List<BillDetailDTO> getListbilldetais() { return listbilldetais; }
    public void setListbilldetais(List<BillDetailDTO> listbilldetais) {
        this.listbilldetais = listbilldetais;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTotalPayment() { return totalPayment; }
    public void setTotalPayment(int totalPayment) { this.totalPayment = totalPayment; }

    public String getTimestart() { return timestart; }
    public void setTimestart(String timestart) { this.timestart = timestart; }

    public String getTimeend() { return timeend; }
    public void setTimeend(String timeend) { this.timeend = timeend; }
}
