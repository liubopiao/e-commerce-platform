package dto;

public class Shop {
    // 基础信息
    private Long shopId;               // 店铺ID（数据库自增）
    private int userId;                //对应用户ID
    private String shopName;           // 店铺名称（对应username）
    private String password;           // 登录密码

    // 联系信息
    private String contactPerson;      // 联系人姓名（对应peiceName）
    private String contactPhone;       // 联系电话（对应phone）
    private String gender;             // 性别（对应sex）

    // 地址信息
    private String province;           // 省份
    private String district;           // 地区（对应district）
    private String detailAddress;      // 详细地址（对应detailAddress）

    public Shop(){}//无参构造函数

    public Shop(Long id, String shopName, String password, String contactPerson, String contactPhone, String gender, String province, String district, String detailAddress) {
        this.shopId = id;
        this.shopName = shopName;
        this.password = password;
        this.contactPerson = contactPerson;
        this.contactPhone = contactPhone;
        this.gender = gender;
        this.province = province;
        this.district = district;
        this.detailAddress = detailAddress;
    }

    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
