import oss2


def upload_json_to_oss(local_file_path, object_name):
    # 检查 object_name 是否有效
    if not object_name or not isinstance(object_name, str):
        raise ValueError("object_name 不能为空，且必须为字符串")

    # 打印调试信息
    print(f"正在上传文件到OSS，object_name: {object_name}")

    # 初始化 OSS 客户端
    auth = oss2.Auth('LTAI5tPMpstgBF7NQL4um5m4', 'QvdomdMUau99UFZnZz4wXpGQ0FKEGy')
    bucket_name = 'my-json-bucket'  # 确保 Bucket 名称正确
    endpoint = 'https://my-json-bucket.oss-cn-wuhan.aliyuncs.com'  # 确保 Endpoint 正确
    bucket = oss2.Bucket(auth, endpoint, bucket_name)

    try:
        # 读取本地文件
        with open(local_file_path, 'rb') as f:
            data = f.read()

        # 上传文件到 OSS
        result = bucket.put_object(
            object_name,
            data,
            headers={'Content-Type': 'application/json'}
        )

        # 检查上传结果
        if result.status == 200:
            print(f"文件上传成功！ETag: {result.etag}")
            print(f"文件URL: {bucket._make_url(object_name)}")
            return True
        else:
            print(f"上传失败，状态码：{result.status}")
            return False

    except oss2.exceptions.OssError as e:
        print(f"OSS操作出错: {e}")
        return False
    except IOError as e:
        print(f"文件操作出错: {e}")
        return False


# 使用示例
if __name__ == "__main__":
    local_json_file = r"C:\Users\35073\Desktop\3d955b0861f25b416154fda195f76d06_ffc1e7b3beb7891884a934543970868a_8\排课结果\教师课表\0004_苏强_teacher_schedule.json"  # 本地文件路径
    oss_object_name = '排课结果/data.json'  # OSS中的文件路径/名称

    upload_json_to_oss(local_json_file, oss_object_name)