export const useUploadFile = () => {
    var input = document.createElement("input")
    input.hidden = true
    input.type = "file"
    input.click()
    return new Promise<File>(res => {
        input.onchange = () => {
            var files = input.files
            if (files?.length == 1) {
                res(files[0])
            }
        }
    })
}

export const toBase64 = (file: File) => {
    var reader = new FileReader()
    reader.readAsDataURL(file)
    return new Promise<string>(res => {
        reader.onload = () => {
            res(reader.result as string)
        }
    })
}

export const toText = (file: File) => {
    var reader = new FileReader()
    reader.readAsText(file)
    return new Promise<string>(res => {
        reader.onload = () => {
            res(reader.result as string)
        }
    })
}