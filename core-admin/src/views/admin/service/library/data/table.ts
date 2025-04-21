import { Library, LibrarySize } from "@/api/service/library/types";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";

interface LibraryQuery {
  name: string;
  type: string;
  share: string;
  orderByColumn: string;
  word: string;
  sizeId: string;
  mode: "1" | "0";
}
export const queryObj: LibraryQuery = {
  name: "",
  type: "",
  share: "0",
  orderByColumn: "res_id",
  word: "",
  sizeId: "",
  mode: "0"
};
export const libraryKeys = ref();

export const libraryTable = useTable<Library>();
export const libraryQuery = useQuery<Library>({
  scope: ENUM_DATA_SCOPE.THIS_SHOP_AND_SHARED,
  ...queryObj
});
export const librarySizeData = ref<LibrarySize[]>([]);
