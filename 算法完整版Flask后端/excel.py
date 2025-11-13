import pandas as pd
import warnings
from functools import lru_cache

# 忽略 openpyxl 的警告
warnings.filterwarnings("ignore", category=UserWarning, module="openpyxl")


class ExcelDataLoader:
    """
    单例模式封装 Excel 数据加载，避免重复读取文件。
    """
    _instance = None

    def __new__(cls):
        if not cls._instance:
            cls._instance = super().__new__(cls)
            cls._instance._load_data()
        return cls._instance

    def _load_data(self):
        """
        加载所有 Excel 文件数据并缓存。
        """
        try:
            # 一次性加载所有必要数据
            self.schedule_df = pd.read_excel('示例数据/排课任务.xlsx', header=1)
            self.class_df = pd.read_excel('示例数据/班级数据.xls', header=1)
            self.room_df = pd.read_excel('示例数据/教室信息.xls', header=1)

            # 列名清洗，去除 BOM 字符和多余空格
            for df in [self.schedule_df, self.class_df, self.room_df]:
                df.columns = df.columns.str.replace("\ufeff", "").str.strip()

            # 更新列名映射
            self.schedule_df.columns = [
                "学年学期", "课程编号", "课程名称", "教师工号", "任课教师", "教学班组成", "教学班编号",
                "课程归属", "课程学分", "教学班名称", "学时类型", "开课学时", "排课学时", "总学时",
                "排课优先级", "教学班人数", "课程性质", "开课校区", "是否外聘", "开课院系", "开课周次学时",
                "连排节次", "指定教室类型", "指定教室", "指定教学楼", "指定时间"
            ]

            # 数据验证和清理
            self._validate_and_clean_data()
        except Exception as e:
            print(f"加载Excel数据时出错: {str(e)}")
            raise

    def _validate_and_clean_data(self):
        """
        验证和清理加载的数据
        """
        # 验证教室信息
        required_room_columns = ["教室编号", "教室名称", "校区", "教室类型", "教学楼", "最大上课容纳人数"]
        missing_columns = [col for col in required_room_columns if col not in self.room_df.columns]
        if missing_columns:
            raise ValueError(f"教室信息表缺少必要列: {missing_columns}")

        # 清理教室信息
        self.room_df = self.room_df.dropna(subset=["教室编号"])  # 删除教室编号为空的行
        self.room_df["教室编号"] = self.room_df["教室编号"].astype(str).str.strip()
        self.room_df["校区"] = self.room_df["校区"].fillna("主校区")  # 默认校区
        self.room_df["教室类型"] = self.room_df["教室类型"].fillna("普通教室")  # 默认教室类型
        self.room_df["最大上课容纳人数"] = pd.to_numeric(self.room_df["最大上课容纳人数"], errors='coerce').fillna(
            50)  # 默认容量

    @lru_cache(maxsize=None)
    def get_room_info(self):
        """
        获取教室信息，返回字典格式。
        键为教室编号，值为教室详细信息。
        """
        room_dict = {}
        for _, row in self.room_df.iterrows():
            room_id = str(row["教室编号"]).strip()
            if not room_id:
                continue
            room_dict[room_id] = {
                "campus": row["校区"],
                "room_type": row["教室类型"],
                "teaching_building": row["教学楼"],
                "教室名称": row["教室名称"],
                "最大上课容纳人数": row["最大上课容纳人数"]
            }
        return room_dict

    @lru_cache(maxsize=None)
    def get_teaching_class_info(self):
        """
        获取教学班信息，返回按排课优先级排序的教学班列表。
        """
        expected_headers = [
            "学年学期", "课程编号", "课程名称", "教师工号", "任课教师", "教学班组成", "教学班编号",
            "课程归属", "课程学分", "教学班名称", "学时类型", "开课学时", "排课学时", "总学时",
            "排课优先级", "教学班人数", "课程性质", "开课校区", "是否外聘", "开课院系", "开课周次学时",
            "连排节次", "指定教室类型", "指定教室", "指定教学楼", "指定时间"
        ]

        # 确保列名与预期一致
        df = self.schedule_df.copy()
        df.columns = expected_headers

        if "教学班编号" in df.columns:
            unique_field = "教学班编号"
        elif "课程编号" in df.columns:
            unique_field = "课程编号"
        else:
            raise KeyError("找不到教学班编号或课程编号字段")

        df_unique = df.drop_duplicates(subset=[unique_field])
        results = []

        for idx, row in df_unique.iterrows():
            teaching_class_id = row.get("教学班编号", None) or row.get("课程编号", None)
            teaching_class_composition = row.get("教学班组成", None)
            if pd.isna(teaching_class_composition):
                admin_classes = []
            else:
                admin_classes = [s.strip() for s in str(teaching_class_composition)
                .replace("、", ",").split(",") if s.strip()]

            try:
                # 直接读取数值型的排课优先级
                priority = float(row.get("排课优先级", 0))
            except Exception:
                priority = 0.0

            teaching_class = {
                "学年学期": row.get("学年学期", None),
                "course_name": row.get("课程名称", None),
                "course_id": row.get("课程编号", None),
                "teaching_class_id": teaching_class_id,
                "teaching_class_name": row.get("教学班名称", None),
                "teacher_name": row.get("任课教师", None),
                "teacher_id": row.get("教师工号", None),
                "排课优先级": priority,  # 直接保存 Excel 中给定的优先级
                "course_nature": row.get("课程性质", None),
                "total_hours": row.get("总学时", None),
                "course_type": row.get("学时类型", None),
                "class_num": row.get("教学班人数", None),
                "campus": row.get("开课校区", None),
                "course_dept": row.get("开课院系", None),
                "admin_classes": admin_classes,
                # 以下字段用于硬约束判断（指定教室、教学楼、教室类型）
                "指定教室": row.get("指定教室", None),
                "指定教学楼": row.get("指定教学楼", None),
                "指定教室类型": row.get("指定教室类型", None),
                # 新增：连排节次和开课周次学时
                "连排节次": row.get("连排节次", None),
                "开课周次学时": row.get("开课周次学时", None)
            }
            results.append(teaching_class)

        # 根据排课优先级排序，数值越大者优先调度
        results.sort(key=lambda tc: tc["排课优先级"], reverse=True)
        return results

    @lru_cache(maxsize=None)
    def get_admin_class_info(self):
        """
        获取行政班信息，返回以行政班名称为键的字典。
        """
        admin_info = {}
        for idx, row in self.class_df.iterrows():
            class_name = row.get("班级名称", None)
            if pd.isna(class_name):
                continue
            class_name = str(class_name).strip()
            admin_info[class_name] = {
                "class_id": row.get("班级编号", None),
                "class_name": class_name,
                "department": row.get("所属院系", None),
                "campus": row.get("校区", None),  # 行政班所在校区
                "class_num": row.get("班级人数", None)
            }
        return admin_info

    @lru_cache(maxsize=None)
    def get_room_id_all(self):
        """
        返回所有可选教室的编号列表。
        """
        return self.room_df["教室编号"].dropna().tolist()

    @lru_cache(maxsize=None)
    def get_class_name_all(self):
        """
        返回所有班级名称列表。
        """
        return self.class_df["班级名称"].dropna().tolist()

    @lru_cache(maxsize=None)
    def get_class_id_all(self):
        """
        返回所有班级编号列表。
        """
        return self.class_df["班级编号"].dropna().tolist()

    @lru_cache(maxsize=None)
    def get_room_name_all(self):
        """
        返回所有教室名称列表。
        """
        return self.room_df["教室名称"].dropna().tolist()

    def get_course_info_from_excel(self, class_name):
        """
        根据班级名称获取课程信息。
        """
        result = []
        for index, row in self.schedule_df.iterrows():
            class_s = str(row['教学班组成'])
            if class_s != 'nan' and class_name in class_s:
                result.append({
                    "course_name": row['课程名称'],
                    "course_id": row['课程编号'],
                    "class_name": class_name,
                    "teacher_name": row['任课教师'],
                    "teacher_id": row['教师工号']
                })
        return result

    def get_max_class_capacity(self, classroom_id):
        """获取教室最大容量（复用已加载数据）"""
        room_info = self.room_df.set_index("教室编号").to_dict(orient="index")
        return room_info.get(classroom_id, {}).get("最大上课容纳人数")

    def get_class_people_number(self, course_id):
        """获取课程人数（带列名校验）"""
        # 列名存在性检查
        required_col = "课程编号"
        if required_col not in self.schedule_df.columns:
            raise KeyError(f"列 '{required_col}' 不存在于排课数据，实际列名：{self.schedule_df.columns.tolist()}")

        match = self.schedule_df[self.schedule_df[required_col] == course_id]
        return match.iloc[0]["教学班人数"] if not match.empty else None

    @lru_cache(maxsize=None)
    def get_matching_rooms(self, campus, room_type):
        """
        获取指定校区和类型的教室列表。

        参数：
            campus: 校区名称
            room_type: 教室类型

        返回：
            匹配的教室编号列表
        """
        matching_rooms = []
        for _, row in self.room_df.iterrows():
            if (row["校区"] == campus and
                    row["教室类型"] == room_type):
                matching_rooms.append(str(row["教室编号"]).strip())
        return matching_rooms

    def get_filtered_rooms(self, required_campus, required_room_type):
        """
        获取过滤后的教室列表，如果找不到完全匹配的教室，则返回所有可用教室。

        参数：
            required_campus: 要求的校区
            required_room_type: 要求的教室类型

        返回：
            教室编号列表
        """
        matching_rooms = self.get_matching_rooms(required_campus, required_room_type)
        if not matching_rooms:
            print(f"【重要警告】校区={required_campus}, 类型={required_room_type} 无可用教室，教学班ID={self.current_tc['teaching_class_id']}")  # 添加教学班ID
            return self.get_room_id_all()
        return matching_rooms


# 单例实例化
excel_loader = ExcelDataLoader()

# 对外提供的方法
get_room_info = excel_loader.get_room_info
get_teaching_class_info = excel_loader.get_teaching_class_info
get_admin_class_info = excel_loader.get_admin_class_info
get_room_id_all = excel_loader.get_room_id_all
get_class_name_all = excel_loader.get_class_name_all
get_class_id_all = excel_loader.get_class_id_all
get_room_name_all = excel_loader.get_room_name_all
get_course_info_from_excel = excel_loader.get_course_info_from_excel
get_max_class_capacity = excel_loader.get_max_class_capacity
get_class_people_number = excel_loader.get_class_people_number
get_filtered_rooms = excel_loader.get_filtered_rooms